/*
 * Copyright (c) 2026 Kalishak
 *
 * Licensed under the MIT license
 * See LICENSE file for more details
 */

package io.kalishak.galacticraftlegacy.client.model.gear;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.GearRenderState;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

public class ParachuteModel<S extends EntityRenderState> extends Model<S> {
    private final ModelPart parachute;
    private final ModelPart parachuteSideLeft;
    private final ModelPart parachuteSideRight;
    private final ModelPart leftString;
    private final ModelPart rightString;
    private final ModelPart leftRearString;
    private final ModelPart rightRearString;

    public ParachuteModel(ModelPart root) {
        super(root, RenderTypes::entitySolid);
        this.parachuteSideLeft = root.getChild("parachute_left");
        this.parachute = root.getChild("parachute");
        this.parachuteSideRight = root.getChild("parachute_right");
        this.leftString = root.getChild("left_string");
        this.rightString = root.getChild("right_string");
        this.leftRearString = root.getChild("left_rear_string");
        this.rightRearString = root.getChild("right_rear_string");
    }

    public static LayerDefinition createParachuteLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        partdefinition.addOrReplaceChild("parachute_left",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-20.0F, -45.0F, -20.0F, 10.0F, 2.0F, 40.0F),
                PartPose.offsetAndRotation(-5.85F, -11.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("parachute",
                CubeListBuilder.create().texOffs(0, 42)
                        .addBox(-20.0F, -45.0F, -20.0F, 40.0F, 2.0F, 40.0F),
                PartPose.offsetAndRotation(9F, -7F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("parachute_right",
                CubeListBuilder.create().texOffs(0, 0)
                        .addBox(-20.0F, -45.0F, -20.0F, 10.0F, 2.0F, 40.0F),
                PartPose.offsetAndRotation(-2.15F, 4.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("left_string",
                CubeListBuilder.create().texOffs(100, 0)
                        .addBox(-0.5F,  0.0F, -0.5F, 1.0F, 40.0F, 1.0F),
                PartPose.offsetAndRotation(9.0F, 3.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_string",
                CubeListBuilder.create().texOffs(100, 0)
                        .addBox(-0.5F,  0.0F, -0.5F, 1.0F, 40.0F, 1.0F),
                PartPose.offsetAndRotation(9.0F, 3.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("left_rear_string",
                CubeListBuilder.create().texOffs(100, 0)
                        .addBox(-0.5F,  0.0F, -0.5F, 1.0F, 40.0F, 1.0F),
                PartPose.offsetAndRotation(9.0F, 3.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );

        partdefinition.addOrReplaceChild("right_rear_string",
                CubeListBuilder.create().texOffs(100, 0)
                        .addBox(-0.5F,  0.0F, -0.5F, 1.0F, 40.0F, 1.0F),
                PartPose.offsetAndRotation(9.0F, 3.0F, 2.0F, 0.0F, 0.0F, 0.0F)
        );
        
        return LayerDefinition.create(meshdefinition, 256, 256);
    }

    @Override
    public void setupAnim(@NonNull S renderState) {
        super.setupAnim(renderState);

        this.parachuteSideLeft.zRot = 210F / Mth.RAD_TO_DEG;
        this.parachute.zRot = 180F / Mth.RAD_TO_DEG;
        this.parachuteSideRight.zRot = -210F / Mth.RAD_TO_DEG;
        this.leftString.zRot = (155F + 180F) / Mth.RAD_TO_DEG;
        this.leftString.xRot = 23F / Mth.RAD_TO_DEG;
        this.rightString.zRot = (155F + 180F) / Mth.RAD_TO_DEG;
        this.rightString.xRot = -23F / Mth.RAD_TO_DEG;

        this.leftRearString.zRot = -(155F + 180F) / Mth.RAD_TO_DEG;
        this.leftRearString.xRot = 23F / Mth.RAD_TO_DEG;
        this.rightRearString.zRot = -(155F + 180F) / Mth.RAD_TO_DEG;
        this.rightRearString.xRot = -23F / Mth.RAD_TO_DEG;

        if (renderState instanceof AvatarRenderState && renderState.getRenderDataOrDefault(GearRenderState.IS_PARACHUTE_OPEN, false)) {
            this.parachuteSideLeft.zRot = 30F / Mth.RAD_TO_DEG;
            this.parachuteSideRight.zRot = -30F / Mth.RAD_TO_DEG;
            this.leftString.zRot = 155F / Mth.RAD_TO_DEG;
            this.leftString.xRot = 23F / Mth.RAD_TO_DEG;
            this.rightString.zRot = 155F / Mth.RAD_TO_DEG;
            this.rightString.xRot = -23F / Mth.RAD_TO_DEG;
            this.leftRearString.zRot = -155F / Mth.RAD_TO_DEG;
            this.leftRearString.xRot = 23F / Mth.RAD_TO_DEG;
            this.rightRearString.zRot = -155F / Mth.RAD_TO_DEG;
            this.rightRearString.xRot = -23F / Mth.RAD_TO_DEG;
        }
    }
}
