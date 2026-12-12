package namelessju.snotscounter.client;

import net.minecraft.network.chat.Component;
import net.minecraft.util.StringDecomposer;
import org.apache.commons.lang3.StringUtils;

public class ChatParser
{
    private final SnotsCounterClient mod;

    private int singleSnifflesStreak = 0;

    public ChatParser(SnotsCounterClient mod)
    {
        this.mod = mod;
    }

    public void parseMessage(Component message)
    {
        String plainText = StringDecomposer.getPlainText(message);

        if (!plainText.startsWith("[NPC] Snots:")) return;

        String npcMessageContent = plainText.substring(12).trim();

        int snifflesCount;
        if (npcMessageContent.equals("ACHOO!"))
        {
            mod.achoo();
            snifflesCount = 15;
            singleSnifflesStreak = 0;
        }
        else
        {
            snifflesCount = StringUtils.countMatches(npcMessageContent, "*sniffles*");
            if (snifflesCount <= 0) return;
            if (snifflesCount == 1)
            {
                mod.addSnifflesTry();
                singleSnifflesStreak ++;
            }
            else
            {
                singleSnifflesStreak = 0;
            }
        }

        mod.updateStreaks(singleSnifflesStreak, snifflesCount);
    }
}