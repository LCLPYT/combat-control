package work.lclpnet.combatctl.cmd;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.permissions.*;

import java.util.Locale;
import java.util.regex.Pattern;

import static work.lclpnet.combatctl.CCModInit.identifier;

/**
 * Permission nodes of combat-control. A source passes a check if it either has the permission node
 * (e.g. granted by a permission mod) or has at least the given permission level (e.g. operators).
 */
public final class CCPermissions {

    private static final Pattern CAMEL_CASE = Pattern.compile("([a-z0-9])([A-Z])");

    private CCPermissions() {}

    public static void register() {
        Registry.register(BuiltInRegistries.PERMISSION_CHECK_TYPE, identifier("node_or_level"), NodeOrLevel.MAP_CODEC);
    }

    /**
     * Creates the permission node {@code combat-control:<suffix>}.
     * Camel case parts of the suffix are converted to snake case, as identifiers must be lowercase.
     * @param suffix The node suffix, e.g. {@code command.combat.set.modernDamageValues}.
     * @return The permission node.
     */
    public static Permission permission(String suffix) {
        String path = CAMEL_CASE.matcher(suffix).replaceAll("$1_$2").toLowerCase(Locale.ROOT);

        return Permission.Atom.create(identifier(path));
    }

    public static PermissionCheck nodeOrGamemaster(String suffix) {
        return new NodeOrLevel(permission(suffix), PermissionLevel.GAMEMASTERS);
    }

    public static PermissionProviderCheck<CommandSourceStack> require(String suffix) {
        return Commands.hasPermission(nodeOrGamemaster(suffix));
    }

    public static boolean isMissingPermission(CommandSourceStack source, String suffix) {
        return !nodeOrGamemaster(suffix).check(source.permissions());
    }

    public record NodeOrLevel(Permission node, PermissionLevel level) implements PermissionCheck {

        public static final MapCodec<NodeOrLevel> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Permission.CODEC.fieldOf("node").forGetter(NodeOrLevel::node),
                PermissionLevel.CODEC.fieldOf("level").forGetter(NodeOrLevel::level)
        ).apply(i, NodeOrLevel::new));

        @Override
        public boolean check(PermissionSet source) {
            return source.hasPermission(node) || source.hasPermission(new Permission.HasCommandLevel(level));
        }

        @Override
        public MapCodec<NodeOrLevel> codec() {
            return MAP_CODEC;
        }
    }
}
