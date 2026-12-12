package work.lclpnet.combatctl.mixin.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.Snowball;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableBallProjectile;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import work.lclpnet.combatctl.api.CombatControlClient;
import work.lclpnet.combatctl.impl.ClassicSnowballParticle;

@Mixin(ThrowableBallProjectile.class)
public class ThrowableBallProjectileMixin {

    @Inject(
            method = "handleEntityEvent",
            at = @At("HEAD"),
            cancellable = true
    )
    public void combatControl$classicSnowballParticle(byte id, CallbackInfo ci) {
        if (id != 3 || !((Object) this instanceof Snowball snowball)) return;

        if (!(snowball.level() instanceof ClientLevel level)) return;

        if (!CombatControlClient.get().config().isClassicSnowballParticle()) return;

        ClassicSnowballParticle.spawn(level, snowball.getX(), snowball.getY(), snowball.getZ(), 8);

        ci.cancel();
    }
}
