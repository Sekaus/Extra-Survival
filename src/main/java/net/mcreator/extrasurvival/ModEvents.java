package net.mcreator.extrasurvival;

import net.mcreator.extrasurvival.ai.TemptByBaitGoal;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.EntityType;

import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Iterator;

@Mod.EventBusSubscriber
public class ModEvents {
    private static final double SPEED = 1.0D;
    private static final int SEARCH_RADIUS = 16;
    private static final int SEARCH_COOLDOWN = 20;

    private static void attachBaitGoal(PathfinderMob mob) {
        if (mob == null || mob.level().isClientSide()) return;

        // Remove the existing TemptGoal if it exists
        if (mob.getType() == EntityType.PIG) {
            Iterator<WrappedGoal> it = mob.goalSelector.getAvailableGoals().iterator();
            while (it.hasNext()) {
                WrappedGoal wrappedGoal = it.next();
                Goal goal = wrappedGoal.getGoal();
                if (goal instanceof TemptGoal) {
                    it.remove();
                    break;
                }
            }
        }

        // Add our custom goal
        TemptByBaitGoal baitGoal = new TemptByBaitGoal(mob, SPEED, SEARCH_RADIUS, SEARCH_COOLDOWN);
        mob.goalSelector.addGoal(1, baitGoal);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof PathfinderMob mob)) return;

        attachBaitGoal(mob);
    }
}