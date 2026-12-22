"use strict";

// Indices follow the counter cycle in Powers.duelDamage.
const weapons = ["Seelentrinker", "Bonecrusher", "Bluttrinker"];
const armor = ["Ohne", "Netherit", "Pfadset", "Elytra + Netherit"];
const thresholds = [0, 10, 25, 50, 100, 250, 500, 1000];
const hearts = [
    [2, 2, 2, 7, 7, 10, 15, 20],
    [0, 2, 4, 7, 10, 15, 22, 30],
    [0, 1, 2, 3, 4, 6, 8, 10]
];

function bonus(k) {
    if (k < 100) return Math.floor(k / 5);
    if (k < 300) return 20 + Math.floor((k - 100) / 20);
    if (k < 800) return 30 + Math.floor((k - 300) / 50);
    return 40 + Math.min(10, Math.floor((k - 800) / 100));
}

function fighter(w, gear, {kills:k, essence, accuracy, delay, tactics=false, speed=24}) {
    const n = gear === 2 ? essence : 0;
    const soul = w === 0, bone = w === 1, blood = w === 2;
    const stage = thresholds.findLastIndex(t => n >= t);
    const strength = Math.max(!soul && n >= 250 ? (n >= 1000 ? 2 : 1) : 0,
        soul ? (k >= 180 ? 2 : k >= 30 ? 1 : 0) : blood && k >= 50 ? 2 : 0);
    const crit = k >= (soul ? 10 : 40);
    const sharp = (blood && k >= 5) || (soul && k >= 110);
    const jump = tactics && bone;
    const smash = jump && gear === 2;
    const flight = gear === 3;
    const charge = blood && (tactics || flight);
    // Discrete approach estimates on flat terrain. A normal hop cannot smash.
    const fall = smash ? (n >= 1000 ? 13 : 6) : 0;
    const smashBonus = 4*Math.min(3,fall) + 2*Math.min(5,Math.max(0,fall-3))
        + Math.max(0,fall-8) + (k >= 5 ? 5*fall : 0);
    const kinetic = charge ? Math.floor(1.2 * (flight ? speed : 5.6)) : 0;
    const wind = smash && k >= 30;
    const approach = smash ? (n >= 1000 ? 39 : 27) : jump ? 9 : charge ? (flight ? 32 : 16) : 0;
    const cycle = smash ? Math.max(34,approach+4) : charge ? (flight ? 50 : 32) : [13,34,23][w];
    return {
        approach, wind, fall, charge, flight,
        mist: tactics && blood && n >= 50,
        // Time before impact outside the opponent's melee range.
        away: smash ? approach-6 : charge ? approach : 0,
        style: smash ? "Titansprung" : jump ? "Sprungkrit" : flight ? "Fluganflug" :
            charge ? "Ansturm" : soul ? "Dauerangriff" : "Bodenkampf",
        armorPoints: flight ? 12 : gear ? 20 : 0,
        w, gear, accuracy: accuracy / 100, delay,
        hp: 20 + (gear === 2 ? 2 * hearts[w][stage] : 0),
        toughness: (flight ? 9 : 12) + (bone && gear === 2 ? (n >= 1000 ? 12 : 5) : 0),
        resistance: Math.max(soul && k >= 30 ? (k >= 170 ? 2 : 1) : 0,
            !blood && n >= 25 ? (bone && n >= 1000 ? 2 : 1) : 0),
        raw: ([8, 6, 5][w] + bonus(k) + 3 * strength + kinetic + smashBonus) * (crit || jump ? 1.5 : 1) + (sharp ? 5.5 : 0),
        breach: bone && k >= 75,
        interval: cycle + delay,
        regen: soul && k >= 190 ? 25 : soul && n >= 10 ? 50 : bone && n >= 50 ? 100 : Infinity,
        shield: soul && n >= 100,
        overflow: blood && n >= 25,
        drain: blood && k >= 10
    };
}

function damage(a, b, caps) {
    const defense = b.armorPoints && !a.breach ? Math.max(b.armorPoints*.2, b.armorPoints - a.raw / (2 + b.toughness / 4)) : 0;
    const counter = b.gear === 2 && (a.w + 1) % 3 === b.w;
    return Math.min(caps[a.w], a.raw * (1 - defense / 25) * .6)
        * (counter ? 1.15 : 1) * (1 - .2 * b.resistance);
}

function simulate(a, b, rounds, seed, caps) {
    function random() {
        seed = (Math.imul(seed, 1664525) + 1013904223) >>> 0;
        return seed / 4294967296;
    }
    const fighters = [a,b];
    const hit = [damage(a,b,caps), damage(b,a,caps)];
    const wins = [0,0];
    const attempts = [0,0], hits = [0,0], dodges = [0,0], falls = [0,0];
    let ticks = 0;
    const limit = 1200;
    for (let r = 0; r < rounds; r++) {
        const hp = [a.hp,b.hp], shield = [0,0];
        const attack = fighters.map(f => f.approach + f.delay + Math.floor(random() * 5));
        const depart = fighters.map((f,i)=>f.charge ? 0 : attack[i]-f.away);
        const mistReady = [0,0];
        const heal = [a.regen,b.regen];
        let recharge = a.shield || b.shield ? 200 : Infinity;
        let t;
        while ((t = Math.min(...attack, ...heal, recharge)) <= limit) {
            for (let i = 0; i < 2; i++) {
                if (heal[i] === t) {
                    hp[i] = Math.min(fighters[i].hp, hp[i] + 1);
                    heal[i] += fighters[i].regen;
                }
                if (recharge === t && fighters[i].shield) shield[i] = Math.min(6, shield[i] + 2);
            }
            if (recharge === t) recharge += 200;
            // Randomize server ordering for attacks on the same tick.
            const first = attack[0] === attack[1] && random() < .5 ? 1 : 0;
            for (const i of [first, 1-first]) {
                if (attack[i] !== t) continue;
                const f = fighters[i], j = 1-i;
                const target = fighters[j];
                // A grounded attacker holds a ready swing until the enemy returns.
                // A committed pass or smash can miss a moving target entirely.
                const reach = f.charge ? 4 : target.charge ? 0 : 1;
                const distant = target.away && t >= depart[j] && t < attack[j]-reach;
                if (distant && !f.away) {
                    attack[i] = attack[j] + f.delay;
                    continue;
                }
                attempts[i]++;
                const aimed = !distant && random() < f.accuracy;
                const dodge = aimed && target.mist && t >= mistReady[j];
                if (dodge) {
                    mistReady[j] = t + 240;
                    dodges[j]++;
                }
                const landed = aimed && !dodge;
                attack[i] += f.interval + (f.away ? Math.floor(random()*7) : 0);
                depart[i] = f.flight ? t+5 : attack[i] - f.away;
                if (landed && f.wind) depart[i] = t+3;
                if (!landed) {
                    if (f.fall) {
                        falls[i]++;
                        const loss = (f.fall-3)*(1-.2*f.resistance);
                        hp[i] -= Math.max(0,loss-shield[i]);
                        shield[i] = Math.max(0,shield[i]-loss);
                        if (hp[i] <= 0) {
                            wins[j]++;
                            break;
                        }
                    }
                    continue;
                }
                hits[i]++;
                const taken = Math.max(0, hit[i] - shield[j]);
                shield[j] = Math.max(0, shield[j] - hit[i]);
                hp[j] -= taken;
                if (hp[j] <= 0) {
                    wins[i]++;
                    break;
                }
                const drain = f.drain ? Math.min(2,taken) :
                    f.w === 2 && f.gear === 2 ? Math.min(2,taken / 4) : 0;
                if (f.overflow) shield[i] = Math.min(10, shield[i] + Math.max(0,hp[i]+drain-f.hp));
                hp[i] = Math.min(f.hp,hp[i]+drain);
            }
            if (Math.min(...hp) <= 0) break;
        }
        ticks += Math.min(t,limit);
    }
    return {attempts, hits, dodges, falls, wins, draws: rounds-wins[0]-wins[1], seconds:ticks/20/rounds, hit};
}

if (typeof module !== "undefined") module.exports = {fighter, bonus, damage, simulate};

