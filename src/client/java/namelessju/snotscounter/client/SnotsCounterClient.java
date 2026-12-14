package namelessju.snotscounter.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

public class SnotsCounterClient implements ClientModInitializer
{
    public static final Logger LOGGER = LoggerFactory.getLogger("Snots Counter");

    private static SnotsCounterClient instance;

    public static SnotsCounterClient instance()
    {
        return instance;
    }

    public static void sendChatMessage(Component content)
    {
        sendChatMessage(content, false);
    }

    public static void sendChatMessage(Component content, boolean subtle)
    {
        //noinspection DataFlowIssue
        Minecraft.getInstance().gui.chatListener().handleSystemMessage(
            Component.empty().withStyle(subtle ? Style.EMPTY.withColor(TextColor.DARK_GRAY).withItalic(true) : Style.EMPTY)
                .append(Component.empty().withColor(subtle ? null : TextColor.GRAY)
                    .append("[")
                    .append(Component.literal("Snots Counter").withColor(subtle ? null : TextColor.GREEN))
                    .append("] ")
                )
                .append(content),
            true
        );
    }


    public final PersistentData persistentData = new PersistentData(FabricLoader.getInstance().getConfigDir());
    public final PlayerLocationHandler playerLocationHandler = new PlayerLocationHandler();
    private final ChatParser chatParser = new ChatParser(this);
    private final HudOverlay hudOverlay = new HudOverlay(this);

    private int currentSnifflesCount = 0;
    private long lastSniffleTimestamp = -1L;

    public SnotsCounterClient()
    {
        instance = this;
    }

    @Override
    public void onInitializeClient()
    {
        HypixelModApiImplementation.init(this);

        persistentData.load();
        persistentData.save();

        hudOverlay.update();

        SnotsCounterClient.LOGGER.info("Client initialized");
    }

    public int getCurrentSnifflesCount()
    {
        return currentSnifflesCount;
    }

    public void onSystemChatMessage(Component message)
    {
        if (playerLocationHandler.isInDeepCaverns())
        {
            chatParser.parseMessage(message);
        }
    }

    public void extractHudOverlays(GuiGraphicsExtractor guiGraphics)
    {
        if (playerLocationHandler.isNearSnots() && !Minecraft.getInstance().debugEntries.isOverlayVisible())
        {
            hudOverlay.extractRenderState(guiGraphics);
        }
    }

    public void sniffle(int currentSingleSnifflesStreak, int currentSnifflesCount)
    {
        long now = System.currentTimeMillis();

        if (currentSingleSnifflesStreak >= 1) persistentData.snifflesTries ++;

        if (currentSingleSnifflesStreak > persistentData.highestSingleSnifflesStreak)
        {
            persistentData.highestSingleSnifflesStreak = currentSingleSnifflesStreak;
        }
        this.currentSnifflesCount = currentSnifflesCount;
        if (currentSnifflesCount > persistentData.highestSniffles)
        {
            persistentData.highestSniffles = currentSnifflesCount;
        }

        persistentData.save();
        hudOverlay.update();

        if (currentSnifflesCount >= 2 && System.getProperty("snotsCounterShowTimeBetweenSniffles") != null && lastSniffleTimestamp >= 0L)
        {
            sendChatMessage(
                Component.literal(
                    "Sniffled " + formatNumber((now - lastSniffleTimestamp) / 1000D, 2) + "s after previous sniffle"
                ),
                true
            );
        }

        lastSniffleTimestamp = now;
    }

    public void achoo()
    {
        sendChatMessage(Component.empty()
            .append(Component.literal("Booger the Fish").withColor(TextColor.RED))
            .append(
                Component.literal(
                " dropped after "
                    + formatNumber(persistentData.snifflesTries - persistentData.snifflesTriesAtLastFish, 0)
                    + " tries"
                ).withColor(TextColor.YELLOW)
            )
        );

        persistentData.snifflesTriesAtLastFish = persistentData.snifflesTries;
        persistentData.save();
        hudOverlay.update();
    }


    public static String formatNumber(double value, int fractionDigits)
    {
        DecimalFormatSymbols decimalSymbols = new DecimalFormatSymbols();
        decimalSymbols.setDecimalSeparator('.');
        decimalSymbols.setGroupingSeparator(',');
        DecimalFormat decimalFormat = new DecimalFormat("#,###.#", decimalSymbols);
        decimalFormat.setMinimumFractionDigits(fractionDigits);
        decimalFormat.setMaximumFractionDigits(fractionDigits);
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        return decimalFormat.format(value);
    }
}