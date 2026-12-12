package namelessju.snotscounter.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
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


    public final PersistentData persistentData = new PersistentData(FabricLoader.getInstance().getConfigDir());
    public final PlayerLocationHandler playerLocationHandler = new PlayerLocationHandler();
    private final ChatParser chatParser = new ChatParser(this);
    private final HudOverlay hudOverlay = new HudOverlay(this);

    private int currentSnifflesCount = 0;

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

    public void addSnifflesTry()
    {
        persistentData.snifflesTries ++;
        persistentData.save();
        hudOverlay.update();
    }

    public void updateStreaks(int currentSingleSnifflesStreak, int currentSnifflesCount)
    {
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
    }

    public void achoo()
    {
        Minecraft.getInstance().gui.chatListener().handleSystemMessage(
            Component.empty()
                .append(Component.empty().withColor(TextColor.GRAY)
                    .append("[")
                    .append(Component.literal("Snots Counter").withColor(TextColor.GREEN))
                    .append("] ")
                )
                .append(Component.literal("Booger the Fish").withColor(TextColor.RED))
                .append(
                    Component.literal(
                            " dropped after "
                            + formatInt(persistentData.snifflesTries - persistentData.snifflesTriesAtLastFish)
                            + " tries"
                        )
                        .withColor(TextColor.YELLOW)
                ),
            true
        );

        persistentData.snifflesTriesAtLastFish = persistentData.snifflesTries;
        persistentData.save();
        hudOverlay.update();
    }


    public static String formatInt(int value)
    {
        DecimalFormatSymbols decimalSymbols = new DecimalFormatSymbols();
        decimalSymbols.setDecimalSeparator('.');
        decimalSymbols.setGroupingSeparator(',');
        DecimalFormat decimalFormat = new DecimalFormat("#,###.#", decimalSymbols);
        decimalFormat.setMinimumFractionDigits(0);
        decimalFormat.setMaximumFractionDigits(0);
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        return decimalFormat.format(value);
    }
}