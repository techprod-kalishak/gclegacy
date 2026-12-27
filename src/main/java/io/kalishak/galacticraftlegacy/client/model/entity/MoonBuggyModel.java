package io.kalishak.galacticraftlegacy.client.model.entity;

import io.kalishak.galacticraftlegacy.client.renderer.entity.state.MoonBuggyRenderState;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class MoonBuggyModel extends EntityModel<MoonBuggyRenderState> {
    public MoonBuggyModel(ModelPart root) {
        super(root);
    }

    public static LayerDefinition createLayer() {
        MeshDefinition meshDefinition = new MeshDefinition();
        PartDefinition partDefinition = meshDefinition.getRoot();

        return LayerDefinition.create(meshDefinition, 64, 64);
    }
}
