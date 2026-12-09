package dev.telecomcraft;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

public class RedeemableCashItem extends Item {
    private final long value;

    public RedeemableCashItem(long value, Settings settings) {
        super(settings);
        this.value = value;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return ActionResult.SUCCESS;
        if (WalletManager.deposit(user.getUuid(), value)) {
            if (!user.getAbilities().creativeMode) stack.decrement(1);
            user.sendMessage(Text.literal("Deposited $" + value + ". Balance: $" + WalletManager.getBalance(user.getUuid())), true);
            return ActionResult.SUCCESS;
        }
        user.sendMessage(Text.literal("Could not deposit this banknote."), true);
        return ActionResult.FAIL;
    }
}
