package namelessju.snotscounter.client.mixin;

import namelessju.snotscounter.client.SnotsCounterClient;
import net.minecraft.client.multiplayer.chat.ChatListener;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChatListener.class)
public class ChatListenerMixin
{
    @Inject(
        method = "handleSystemMessage",
        at = @At("HEAD"),
        order = -1000
    )
    private void onSystemMessage(Component message, boolean remote, CallbackInfo ci)
    {
        if (SnotsCounterClient.instance() == null) return;
        SnotsCounterClient.instance().onSystemChatMessage(message);
    }
}