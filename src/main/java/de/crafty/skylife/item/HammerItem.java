package de.crafty.skylife.item;

import de.crafty.skylife.registry.TagRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class HammerItem extends Item {

    private final ToolMaterial material;

    public HammerItem(ToolMaterial toolMaterial, float attackDamage, float attackSpeed, Properties properties) {
        super(properties.tool(toolMaterial, TagRegistry.MINEABLE_WITH_HAMMER, attackDamage, attackSpeed, 0.0F));

        this.material = toolMaterial;
    }

    public ToolMaterial getMaterial() {
        return this.material;
    }
}
