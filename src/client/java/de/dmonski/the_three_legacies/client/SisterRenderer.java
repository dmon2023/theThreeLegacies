package de.dmonski.the_three_legacies.client;

import de.dmonski.the_three_legacies.entity.*;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public final class SisterRenderer extends MobRenderer<Sister,SisterRenderer.State,SisterRenderer.Body> {
    private final Identifier texture;

    SisterRenderer(EntityRendererProvider.Context context, Element element) {
        super(context,new Body(element.style()),.75f);
        texture=Identifier.fromNamespaceAndPath("the_three_legacies","textures/entity/"+element.id+".png");
    }

    static final class State extends LivingEntityRenderState {
        boolean phase;
        float cast;
    }

    @Override public State createRenderState() { return new State(); }
    @Override public Identifier getTextureLocation(State state) { return texture; }
    @Override public void extractRenderState(Sister sister,State state,float partial) {
        super.extractRenderState(sister,state,partial);
        state.phase=sister.getHealth()<=250;
        state.cast=sister.castProgress(partial);
    }

    static final class Body extends EntityModel<State> {
        private final Element element;
        Body(Element element) {
            super(bake(element));
            this.element=element;
        }

        private static ModelPart bake(Element e) {
            var mesh=new MeshDefinition();
            var root=mesh.getRoot();
            var head=root.addOrReplaceChild("head",CubeListBuilder.create()
                    .texOffs(0,0).addBox(-6,-12,-6,12,12,12)
                    .texOffs(52,0).addBox(-7,-13,-6.5f,14,4,14)
                    .texOffs(0,86).addBox(-7,-10,-7,14,2,2),PartPose.offset(0,-16,0));
            head.addOrReplaceChild("hair",CubeListBuilder.create()
                    .texOffs(52,0).addBox(-7,0,0,14,19,3),PartPose.offset(0,-10,5));
            root.addOrReplaceChild("dress",CubeListBuilder.create()
                    .texOffs(0,25).addBox(-7,-16,-4,14,15,8)
                    .texOffs(52,25).addBox(-6,-1,-3,12,5,6)
                    .texOffs(0,49).addBox(-8,4,-5,16,10,10)
                    .texOffs(0,49).addBox(-10,14,-6,20,9,12),PartPose.ZERO);
            for (int side : new int[]{-1,1}) {
                var crown=CubeListBuilder.create();
                for (int i=0;i<3;i++) {
                    int length=switch(e) {
                        case FIRE -> 7-2*i;
                        case WATER -> 4+i;
                        case EARTH -> 3+(i%2)*4;
                        case WIND -> 5+i;
                        default -> 4+i;
                    };
                    crown.texOffs(0,90).addBox(side*(1+2*i)-1,-9-length,-7,2,length,2);
                }
                head.addOrReplaceChild("crown"+side,crown,PartPose.ZERO);
                head.addOrReplaceChild("lock"+side,CubeListBuilder.create()
                        .texOffs(60,0).addBox(-1.5f,0,-1,3,e==Element.WATER ? 24 : 14,3),
                        PartPose.offset(side*6,-10,-5));
                var arm=CubeListBuilder.create().texOffs(80,48).addBox(-2,0,-2,4,18,4)
                        .texOffs(8,8).addBox(-2,18,-2,4,4,4);
                if (e==Element.EARTH) arm.texOffs(0,90).addBox(-4,-2,-4,8,7,8);
                root.addOrReplaceChild("arm"+side,arm,PartPose.offset(side*9,-14,0));
                var mantle=CubeListBuilder.create();
                if (e==Element.WIND || e==Element.WATER) {
                    int width=e==Element.WIND ? 12 : 5;
                    for (int i=0;i<width;i++) {
                        int height=20-i;
                        mantle.texOffs(88,80).addBox(side*i*2-1,-i*1.6f,0,3,height,2);
                    }
                } else {
                    for (int i=0;i<4;i++) mantle.texOffs(0,90).addBox(side*2*i-1,-i*2,0,3,7,3);
                }
                root.addOrReplaceChild("mantle"+side,mantle,PartPose.offset(side*6,-10,5));
            }
            return LayerDefinition.create(mesh,128,128).bakeRoot();
        }

        @Override public void setupAnim(State state) {
            super.setupAnim(state);
            var head=root().getChild("head");
            head.yRot=(float)Math.toRadians(state.yRot*.7);
            head.xRot=(float)Math.toRadians(state.xRot*.45);
            float sway=(float)Math.sin(state.ageInTicks*(state.phase ? .24 : .11));
            float step=(float)Math.cos(state.walkAnimationPos*.6)*state.walkAnimationSpeed;
            head.getChild("hair").xRot=.16f+sway*.1f;
            for (int side:new int[]{-1,1}) {
                var arm=root().getChild("arm"+side);
                arm.xRot=-.35f+step*.45f*side+(state.phase ? -.85f+sway*.35f : sway*.14f);
                arm.zRot=side*(-.22f+sway*.08f);
                switch (element) {
                    case FIRE -> arm.xRot-=state.cast*(side>0 ? 1.8f : .45f);
                    case WATER -> arm.yRot=side*state.cast*.8f;
                    case WIND -> arm.zRot-=side*state.cast*1.35f;
                    case EARTH -> arm.xRot-=state.cast*2.35f;
                }
                head.getChild("lock"+side).xRot=-.14f+sway*.09f;
                root().getChild("mantle"+side).yRot=side*(-.45f+sway*(element==Element.WIND ? .42f : .12f));
            }
        }
    }
}
