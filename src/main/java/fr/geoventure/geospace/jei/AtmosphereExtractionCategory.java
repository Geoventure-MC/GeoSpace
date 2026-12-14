package fr.geoventure.geospace.jei;

import fr.geoventure.geospace.rocket.DriveBody;
//? if jei {
import fr.geoventure.geontm.handler.jei.GeoNtmRecipeCategory;
import fr.geoventure.geontm.handler.jei.JEIUniversalHandler;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.registry.AtmosphereMachines;
import fr.geoventure.geospace.trait.CBT_Atmosphere;
import fr.geoventure.geospace.trait.CelestialTraits;
import fr.geoventure.geospace.world.SolarSystem;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.gui.GuiDraw;
import fr.geoventure.geocore.viewer.Drawable;
import fr.geoventure.geocore.viewer.Role;
import fr.geoventure.geocore.viewer.SlotLayout;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

/** Each body's declared atmosphere, with real gas ingredients and its partial pressures. */
public final class AtmosphereExtractionCategory extends GeoNtmRecipeCategory<AtmosphereExtractionCategory.Recipe> {
    private final Drawable slotFrame = Drawable.texture(tex("gui_nei.png"), 5, 87, 18, 18);

    public AtmosphereExtractionCategory() {
        super(SpaceJeiCommon.ATMOSPHERE_EXTRACTION, AtmosphereMachines.ATMO_VENT.get().getName(),
                new ItemStack(AtmosphereMachines.ATMO_VENT.get()), "gui_nei.png");
    }

    public ResourceLocation id() {
        return Ids.parse(type().id());
    }

    public List<Recipe> rows() {
        var rows = new ArrayList<Recipe>();
        // The navigation-body catalogue keeps the authored 1.7 declaration order.
        for (var destination : DriveBody.values()) {
            var body = destination.getBody();
            if (body == null) continue;
            var name = body.name;
            var atmosphere = CelestialTraits.getDefaultTrait(name, CBT_Atmosphere.class);
            if (atmosphere == null) continue;
            var fluids = new ArrayList<Fluid>();
            var pressures = new ArrayList<Double>();
            for (var entry : atmosphere.fluids) {
                fluids.add(Fluids.toVanilla(entry.fluid));
                pressures.add(entry.pressure);
            }
            rows.add(new Recipe(Ids.of(NtmSpace.MOD_ID, "atmosphere_extraction/" + name), body,
                    List.copyOf(fluids), List.copyOf(pressures)));
        }
        return rows;
    }

    @Override
    public void setRecipe(SlotLayout builder, Recipe recipe) {
        var coordinates = JEIUniversalHandler.getOutputCoords(recipe.fluids().size());
        for (var i = 0; i < coordinates.length; i++) {
            var pressure = Math.round(recipe.pressures().get(i) * 1000D) / 1000D + "atm";
            builder.addSlot(Role.OUTPUT, coordinates[i][0], coordinates[i][1]).setBackground(slotFrame, -1, -1)
                    .addFluidStack(recipe.fluids().get(i), 1000)
                    .addTooltipCallback((shown, lines) -> lines.add(Component.literal(pressure)));
        }
        builder.addSlot(Role.CRAFTING_STATION, 75, 31).addItemStack(icon());
    }

    @Override
    public void draw(Recipe recipe, GuiGraphics graphics, double mouseX, double mouseY) {
        super.draw(recipe, graphics, mouseX, mouseY);
        float scroll = (System.currentTimeMillis() % 4000) / 4000F;
        GuiDraw.blitUv(graphics, Ids.of(NtmSpace.MOD_ID, recipe.body().texture()), 32, 12, 32, 32,
                scroll, 0F, 1F + scroll, 1F, 256, 256);
        var name = Component.translatable("body." + recipe.body().name).getString();
        text(graphics, name, 48 - textWidth(name) / 2, 50, 0xFF000000);
    }

    public record Recipe(ResourceLocation id, SolarSystem.Body body, List<Fluid> fluids, List<Double> pressures) {}
}
//?}
