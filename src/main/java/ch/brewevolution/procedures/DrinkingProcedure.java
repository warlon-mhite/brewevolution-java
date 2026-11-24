package ch.brewevolution.procedures;

import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;

import ch.brewevolution.init.BrewevolutionModItems;

public class DrinkingProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		double randomBurping = 0;
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == BrewevolutionModItems.FULL_MUG_ITEM) {
			randomBurping = Math.random();
			if (randomBurping <= 0.35) {
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, new BlockPos((int) x, (int) y, (int) z),
								ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("brewevolution:burp")), SoundSource.PLAYERS, 1, 1);
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("brewevolution:burp")),
								SoundSource.PLAYERS, 1, 1, false);
					}
				}
			}
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 15));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 25));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 30));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
				.getItem() == BrewevolutionModItems.CIDER_GLASS_ITEM) {
			randomBurping = Math.random();
			if (randomBurping <= 0.1) {
				if (world instanceof Level _level) {
					if (!_level.isClientSide()) {
						_level.playSound(null, new BlockPos((int) x, (int) y, (int) z),
								ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("brewevolution:burp")), SoundSource.PLAYERS, 1, 1);
					} else {
						_level.playLocalSound(x, y, z, ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("brewevolution:burp")),
								SoundSource.PLAYERS, 1, 1, false);
					}
				}
			}
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 15));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 25));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 35));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
				.getItem() == BrewevolutionModItems.VODKA_GLASS_ITEM) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 25));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 35));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 45));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
				.getItem() == BrewevolutionModItems.RUM_GLASS_ITEM) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 20));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 30));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 40));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
				.getItem() == BrewevolutionModItems.LIQUEUR_GLASS_ITEM) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 28));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 38));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 48));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == BrewevolutionModItems.MEAD_HORN) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 18));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 25));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 30));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY)
				.getItem() == BrewevolutionModItems.CALVADOS_GLASS_ITEM) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 20));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 30));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 40));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getMainHandItem() : ItemStack.EMPTY).getItem() == BrewevolutionModItems.KVASS_MUG) {
			if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) > 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 5));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 10) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 10));
			} else if ((entity instanceof Player _plr ? _plr.getFoodData().getFoodLevel() : 0) <= 3) {
				entity.getPersistentData().putDouble("alcoholinblood", (entity.getPersistentData().getDouble("alcoholinblood") + 12));
			}
			entity.getPersistentData().putBoolean("Ivresse", (true));
			entity.getPersistentData().putDouble("Ivresse", 1200);
		}
		if (entity.getPersistentData().getBoolean("Ivresse") == true && entity.getPersistentData().getDouble("alcoholinblood") >= 60) {
			if (entity instanceof LivingEntity _entity)
				_entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 1, (false), (true)));
			if (entity instanceof LivingEntity _entity)
				_entity.addEffect(new MobEffectInstance(MobEffects.UNLUCK, 3600, 1, (false), (true)));
			if (entity instanceof LivingEntity _entity)
				_entity.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 2400, 1, (false), (true)));
		}
	}
}
