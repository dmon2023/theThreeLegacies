const test = require("node:test");
const assert = require("node:assert/strict");
const {fighter, bonus, damage, simulate} = require("./model");
const caps = [11,14,9];
const build = (w,gear,kills=50,accuracy=80) =>
    fighter(w,gear,{kills,accuracy,essence:50,delay:2});

test("WeaponDamage thresholds",()=>{
    assert.deepEqual([0,4,5,99,100,299,300,799,800,1800,2000].map(bonus),
        [0,0,1,19,20,29,30,39,40,50,50]);
});
test("armor before cap, counter before resistance",()=>{
    const a = build(0,0,0);
    assert.equal(damage(a,build(1,0),caps),4.8);
    assert.ok(Math.abs(damage(a,build(1,1),caps)-1.2672)<1e-8);
    assert.equal(damage(build(0,0,1800),build(1,2),caps),11*1.15*.8);
    assert.equal(damage(build(1,0,1800),build(2,2),caps),14*1.15);
    assert.equal(damage(build(2,0,1800),build(0,2),caps),9*1.15*.8);
});
test("timeout and misses",()=>{
    const miss=build(0,2,0,0);
    const result=simulate(miss,miss,10,42,caps);
    assert.equal(result.draws,10);
    assert.equal(result.seconds,60);
    assert.deepEqual(simulate(miss,build(1,0,75,100),10,42,caps).wins,[0,10]);
});
test("mirror matches and repeatable seed",()=>{
    for(let w=0;w<3;w++){
        const a=build(w,2);
        const result=simulate(a,a,5000,42,caps);
        assert.deepEqual(result,simulate(a,a,5000,42,caps));
        assert.ok(Math.abs(result.wins[0]-result.wins[1])<300);
    }
});
test("complete default matrix",()=>{
    const builds=Array.from({length:9},(_,i)=>build(Math.floor(i/3),i%3));
    for(const a of builds) for(const b of builds) {
        const r=simulate(a,b,1000,42,caps);
        assert.equal(r.wins[0]+r.wins[1]+r.draws,1000);
        assert.ok(r.seconds>0 && r.seconds<=60);
        assert.ok(r.hit.every(x=>x>0));
    }
});

const tactical = (w,gear,options={})=>fighter(w,gear,{
    kills:50, essence:50, accuracy:80, delay:2, tactics:true, ...options
});

test("flat jumps, titan smash, wind and missed landings",()=>{
    assert.equal(tactical(1,1).fall,0);
    assert.equal(tactical(1,2,{essence:1000}).fall,13);
    assert.equal(tactical(1,2,{kills:29}).wind,false);
    const mace=tactical(1,2,{accuracy:0,essence:0});
    assert.ok(mace.wind);
    const r=simulate(mace,build(0,0,0,0),10,42,caps);
    assert.deepEqual(r.wins,[0,10]);
    assert.deepEqual(r.falls,[70,0]);
});

test("spear starts out of sword range, Elytra removes chest and mist",()=>{
    const spear=tactical(2,2,{accuracy:100});
    const glide=tactical(2,3);
    assert.ok(spear.mist && !glide.mist && !glide.overflow);
    assert.equal(glide.hp,20);
    assert.equal(glide.armorPoints,12);
    assert.equal(glide.toughness,9);
    assert.ok(glide.raw>spear.raw);
    assert.ok(spear.raw>build(2,2).raw);
    const duel=simulate(spear,tactical(0,0,{accuracy:100}),100,42,caps);
    assert.equal(duel.dodges[0],100);
    const first=simulate(spear,{...tactical(0,0),hp:1},100,42,caps);
    assert.equal(first.attempts[1],0);
});

test("tactical matrix completes with reproducible results",()=>{
    const builds=Array.from({length:10},(_,i)=>i===9?tactical(2,3):tactical(Math.floor(i/3),i%3));
    for(const a of builds) for(const b of builds) {
        const r=simulate(a,b,1000,42,caps);
        assert.equal(r.wins[0]+r.wins[1]+r.draws,1000);
        assert.ok(r.seconds>0 && r.seconds<=60);
        assert.deepEqual(r,simulate(a,b,1000,42,caps));
    }
});

