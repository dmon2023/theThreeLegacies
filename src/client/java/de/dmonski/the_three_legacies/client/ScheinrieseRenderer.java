package de.dmonski.the_three_legacies.client;

import de.dmonski.the_three_legacies.entity.Scheinriese;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class ScheinrieseRenderer extends MobRenderer<Scheinriese, LivingEntityRenderState, ScheinrieseRenderer.Body> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("the_three_legacies", "textures/entity/scheinriese.png");

    public ScheinrieseRenderer(EntityRendererProvider.Context context) {
        super(context, new Body(), 0.35f);
    }

    @Override public LivingEntityRenderState createRenderState() { return new LivingEntityRenderState(); }
    @Override public Identifier getTextureLocation(LivingEntityRenderState state) { return TEXTURE; }

    @Override
    public void extractRenderState(Scheinriese mob, LivingEntityRenderState state, float partialTick) {
        super.extractRenderState(mob, state, partialTick);
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        double distance = player.getPosition(partialTick).distanceTo(mob.getPosition(partialTick));
        state.scale *= 1 + 7 * Math.clamp((float) (distance - 4) / 60, 0f, 1f);
    }

    static final class Body extends EntityModel<LivingEntityRenderState> {
        Body() { super(bake()); }

        private static ModelPart bake() {
            var mesh = new MeshDefinition();
            var root = mesh.getRoot();
            var head = CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-3, -7, -3, 6, 7, 6)
                    .texOffs(24, 0).addBox(-1, -4, -5, 2, 2, 2)
                    .texOffs(64, 0).addBox(-3, -6, 3, 6, 8, 1);
            for (int size = 16; size >= 4; size -= 4) {
                head.texOffs(0, 32).addBox(-size/2, -7 - (16-size)/4, -size/2, size, 1, size);
            }
            head.texOffs(96, 32).addBox(-0.5f, -11, -0.5f, 1, 1, 1);
            root.addOrReplaceChild("head", head, PartPose.offset(0, 1, 0));
            root.addOrReplaceChild("coat", CubeListBuilder.create()
                    .texOffs(32, 0).addBox(-4, 1, -2.5f, 8, 12, 5), PartPose.ZERO);
            for (int side : new int[]{-1, 1}) {
                root.addOrReplaceChild("arm" + side, CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-1.5f, 0, -2, 3, 10, 4)
                        .texOffs(24, 0).addBox(-1, 10, -1, 2, 2, 2),
                        PartPose.offsetAndRotation(side * 5.5f, 1, 0, 0.32f, 0, side * 0.12f));
                root.addOrReplaceChild("leg" + side, CubeListBuilder.create()
                        .texOffs(32, 18).addBox(-2, 0, -2, 4, 8, 4)
                        .texOffs(24, 0).addBox(-1, 8, -1, 2, 2, 2)
                        .texOffs(96, 32).addBox(-1.5f, 10, -2.5f, 3, 1, 4),
                        PartPose.offset(side * 2, 13, 0));
            }
            var braid = CubeListBuilder.create();
            for (int i = 0; i < 8; i++) {
                int width = 5 - i / 2;
                braid.texOffs(64, 2 * i).addBox(-width * 0.5f + (i%2 == 0 ? -0.25f : 0.25f),
                        i * 2, -1, width, 2, 2);
            }
            braid.texOffs(64, 0).addBox(0, 16, -1, 3, 1, 2)
                    .texOffs(64, 4).addBox(2, 15, -1, 1, 1, 2);
            root.addOrReplaceChild("braid", braid, PartPose.offset(0, 1, -3.6f));
            return LayerDefinition.create(mesh, 128, 64).bakeRoot();
        }

        @Override
        public void setupAnim(LivingEntityRenderState state) {
            super.setupAnim(state);
            var head = root().getChild("head");
            head.yRot = (float) Math.toRadians(state.yRot * 0.65);
            head.xRot = (float) Math.toRadians(state.xRot * 0.4);
            float step = (float) Math.cos(state.walkAnimationPos * 0.6662f) * state.walkAnimationSpeed;
            root().getChild("leg1").xRot = step * 0.65f;
            root().getChild("leg-1").xRot = -step * 0.65f;
            var braid = root().getChild("braid");
            braid.zRot = step * 0.06f;
            braid.xRot = -Math.abs(step) * 0.24f;
        }
    }
}
