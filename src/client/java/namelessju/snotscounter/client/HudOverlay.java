package namelessju.snotscounter.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.Mth;

public class HudOverlay
{
    private static final int Y = 10;
    private static final int PADDING = 4;

    private final SnotsCounterClient mod;

    private Component totalTriesText;
    private Component triesSinceLastFishText;
    private Component highestSnifflesCountText;
    private Component snifflesCountText;
    private Component highestSingleSnifflesStreakText;

    public HudOverlay(SnotsCounterClient mod)
    {
        this.mod = mod;
        update();
    }

    public void update()
    {
        PersistentData data = mod.persistentData;
        totalTriesText = Component.literal("Sniffles Tries: " + SnotsCounterClient.formatNumber(data.snifflesTries, 0)).withColor(TextColor.GREEN);
        triesSinceLastFishText = Component.empty().withColor(TextColor.GRAY)
            .append("(Since Last Fish: ")
            .append(
                data.snifflesTriesAtLastFish > 0
                    ? Component.literal(SnotsCounterClient.formatNumber(data.snifflesTries - data.snifflesTriesAtLastFish, 0))
                    : Component.literal("?").setStyle(Style.EMPTY.withObfuscated(true))
            )
            .append(")");
        highestSnifflesCountText = Component.literal(
                "Highest Progress: " + data.highestSniffles + "/15"
            ).withColor(data.highestSniffles >= 15 ? TextColor.GREEN : TextColor.YELLOW);
        snifflesCountText = Component.literal(
                "(Current Progress: " + mod.getCurrentSnifflesCount() + "/15)"
            ).withColor(mod.getCurrentSnifflesCount() >= 15 ? TextColor.GREEN : TextColor.GRAY);
        highestSingleSnifflesStreakText = Component.literal(
                "Max. Singles Streak: " + SnotsCounterClient.formatNumber(data.highestSingleSnifflesStreak, 0)
            ).withColor(TextColor.GRAY);
    }

    public void extractRenderState(final GuiGraphicsExtractor graphics)
    {
        Font font = Minecraft.getInstance().font;

        int contentWidth = 0;
        contentWidth = Math.max(font.width(totalTriesText), contentWidth);
        contentWidth = Math.max(font.width(triesSinceLastFishText), contentWidth);
        contentWidth = Math.max(font.width(highestSnifflesCountText), contentWidth);
        contentWidth = Math.max(font.width(snifflesCountText), contentWidth);
        contentWidth = Math.max(font.width(highestSingleSnifflesStreakText), contentWidth);

        graphics.nextStratum();
        graphics.pose().pushMatrix();
        //noinspection IntegerDivisionInFloatingPointContext
        graphics.pose().translate(graphics.guiWidth() / 2, Y);

        float halfContentWidth = contentWidth/2f;
        graphics.fill(
            -PADDING - Mth.ceil(halfContentWidth), 0,
            Mth.floor(halfContentWidth) + PADDING, 5*font.lineHeight + 3 + PADDING*2,
            0x7F000000
        );

        graphics.nextStratum();
        graphics.pose().translate(0, PADDING);
        graphics.centeredText(font, totalTriesText, 0, 0, 0xFFFFFFFF);
        graphics.centeredText(font, triesSinceLastFishText, 0, font.lineHeight + 1, 0xFFFFFFFF);
        graphics.centeredText(font, highestSnifflesCountText, 0, font.lineHeight*2 + 2, 0xFFFFFFFF);
        graphics.centeredText(font, snifflesCountText, 0, font.lineHeight*3 + 3, 0xFFFFFFFF);
        graphics.centeredText(font, highestSingleSnifflesStreakText, 0, font.lineHeight*4 + 4, 0xFFFFFFFF);

        graphics.pose().popMatrix();
    }
}