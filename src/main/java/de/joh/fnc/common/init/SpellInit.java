package de.joh.fnc.common.init;

import com.mna.Registries;
import com.mna.api.affinity.Affinity;
import com.mna.api.spells.attributes.Attribute;
import com.mna.api.spells.attributes.AttributeValuePair;
import com.mna.api.spells.parts.Shape;
import com.mna.api.spells.parts.SpellEffect;
import de.joh.fnc.FactionsAndCuriosities;
import de.joh.fnc.api.spell.component.SmiteComponent;
import de.joh.fnc.common.spell.component.*;
import de.joh.fnc.common.spell.shape.CounterAttackShape;
import de.joh.fnc.common.spell.shape.PaladinSmiteShape;
import de.joh.fnc.common.util.RLoc;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegisterEvent;

/**
 * Register all spell-components and shapes. Call via the event bus.
 * @author Joh0210
 */
@Mod.EventBusSubscriber(modid = FactionsAndCuriosities.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class SpellInit {
    public static Shape SMITE;
    public static Shape COUNTER_ATTACK;

    public static SpellEffect WILD_DAMAGE;
    public static SpellEffect WILD_MAGIC_COOLDOWN;
    public static SpellEffect GAMBLERS_BLOW_DEFENSIVE;
    public static SpellEffect GAMBLERS_BLOW_OFFENSIVE;
    public static SpellEffect CAUSE_WILD_MAGIC;
    public static SpellEffect RANDOM_TP;
    public static SpellEffect BURNING_SMITE;
    public static SpellEffect CRIPPLING_SMITE;
    public static SpellEffect DISPELLING_SMITE;
    public static SpellEffect SILENCING_SMITE;
    public static SpellEffect HEXING_SMITE;
    public static SpellEffect BOOMING_SMITE;
    public static SpellEffect FINAL_DUAL;
    public static SpellEffect SACRIFICIAL_LAMB;
    public static SpellEffect BLOOD_SACRIFICE;
    public static SpellEffect POSTPONEMENT;
    public static SpellEffect HEX;
    public static SpellEffect HEARTBURN;
    public static SpellEffect FINAL_REST;
    public static SpellEffect FINAL_REST_SMITE;


    @SubscribeEvent
    public static void register(RegisterEvent event) {
        event.register(Registries.Shape.get().getRegistryKey(), (helper) -> {
            helper.register(RLoc.create("shapes/paladin_smite"), SMITE);
            helper.register(RLoc.create("shapes/counter_attack"), COUNTER_ATTACK);
        });
        event.register(Registries.SpellEffect.get().getRegistryKey(), (helper) -> {
            helper.register(RLoc.create("components/wild_damage"), WILD_DAMAGE);
            helper.register(RLoc.create("components/wild_magic_cooldown"), WILD_MAGIC_COOLDOWN);
            helper.register(RLoc.create("components/cause_wild_magic"), CAUSE_WILD_MAGIC);
            helper.register(RLoc.create("components/random_tp"), RANDOM_TP);
            helper.register(RLoc.create("components/burning_smite"), BURNING_SMITE);
            helper.register(RLoc.create("components/crippling_smite"), CRIPPLING_SMITE);
            helper.register(RLoc.create("components/dispelling_smite"), DISPELLING_SMITE);
            helper.register(RLoc.create("components/silencing_smite"), SILENCING_SMITE);
            helper.register(RLoc.create("components/hexing_smite"), HEXING_SMITE);
            helper.register(RLoc.create("components/booming_smite"), BOOMING_SMITE);
            helper.register(RLoc.create("components/gamblers_blow_defensive"), GAMBLERS_BLOW_DEFENSIVE);
            helper.register(RLoc.create("components/gamblers_blow_offensive"), GAMBLERS_BLOW_OFFENSIVE);
            helper.register(RLoc.create("components/final_dual"), FINAL_DUAL);
            helper.register(RLoc.create("components/sacrificial_lamb"), SACRIFICIAL_LAMB);
            helper.register(RLoc.create("components/blood_sacrifice"), BLOOD_SACRIFICE);
            helper.register(RLoc.create("components/postponement"), POSTPONEMENT);
            helper.register(RLoc.create("components/hex"), HEX);
            helper.register(RLoc.create("components/heartburn"), HEARTBURN);
            helper.register(RLoc.create("components/final_rest"), FINAL_REST);
            helper.register(RLoc.create("components/final_rest_smite"), FINAL_REST_SMITE);
        });
    }

    static {
        SpellInit.SMITE = new PaladinSmiteShape(RLoc.create("textures/spell/shape/paladin_smite.png"));
        SpellInit.COUNTER_ATTACK = new CounterAttackShape(RLoc.create("textures/spell/shape/counter_attack.png"));

        SpellInit.FINAL_DUAL = new FinalDualComponent(RLoc.create("textures/spell/component/final_dual.png"));
        SpellInit.POSTPONEMENT = new PostponementSpellEffect(RLoc.create("textures/spell/component/postponement.png"));
        SpellInit.HEX = new HexComponent(RLoc.create("textures/spell/component/hex.png"));
        SpellInit.HEARTBURN = new HeartburnComponent(RLoc.create("textures/spell/component/heartburn.png"));
        SpellInit.FINAL_REST = new FinalRestComponent(RLoc.create("textures/spell/component/final_rest.png"));

        SpellInit.SACRIFICIAL_LAMB = new SacrificialLambComponent(RLoc.create("textures/spell/component/sacrificial_lamb.png"));
        SpellInit.BLOOD_SACRIFICE = new BloodSacrificeComponent(RLoc.create("textures/spell/component/blood_sacrifice.png"));
        SpellInit.WILD_DAMAGE = new WildDamageComponent(RLoc.create("textures/spell/component/wild_damage.png"));
        SpellInit.WILD_MAGIC_COOLDOWN = new WildMagicCooldownComponent(RLoc.create("textures/spell/component/wild_magic_cooldown.png"));
        SpellInit.CAUSE_WILD_MAGIC = new CauseWildMagicComponent(RLoc.create("textures/spell/component/cause_wild_magic.png"));
        SpellInit.RANDOM_TP = new RandomTpComponent(RLoc.create("textures/spell/component/random_tp.png"));
        SpellInit.GAMBLERS_BLOW_DEFENSIVE = new GamblersBlowComponent(RLoc.create("textures/spell/component/gamblers_blow_defensive.png"), true);
        SpellInit.GAMBLERS_BLOW_OFFENSIVE = new GamblersBlowComponent(RLoc.create("textures/spell/component/gamblers_blow_offensive.png"), false);
        SpellInit.BURNING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/burning_smite.png"),
                10, Affinity.FIRE, EffectInit.BURNING_SMITE,
                new AttributeValuePair(Attribute.DURATION, 3.0F, 0.0F, 10.0F, 1.0F, 2.0F));
        SpellInit.CRIPPLING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/crippling_smite.png"),
                15, Affinity.ENDER, EffectInit.CRIPPLING_SMITE,
                new AttributeValuePair(Attribute.DURATION, 5.0F, 5.0F, 20.0F, 5.0F, 3F),
                new AttributeValuePair(Attribute.MAGNITUDE, 1.0F, 1.0F, 2.0F, 1.0F, 10F));
        SpellInit.DISPELLING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/dispelling_smite.png"),
                15, Affinity.ARCANE, EffectInit.DISPELLING_SMITE,
                new AttributeValuePair(Attribute.MAGNITUDE, 1.0F, 1.0F, 3.0F, 1.0F, 10F));
        SpellInit.SILENCING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/silencing_smite.png"),
                20, Affinity.WIND, EffectInit.SILENCING_SMITE,
                new AttributeValuePair(Attribute.DURATION, 5.0F, 5.0F, 15.0F, 1.0F, 10.0F));
        SpellInit.HEXING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/hexing_smite.png"),
                10, Affinity.ENDER, EffectInit.HEXING_SMITE,
                new AttributeValuePair(Attribute.DURATION, 5.0F, 5.0F, 20.0F, 1.0F, 5.0F),
                new AttributeValuePair(Attribute.MAGNITUDE, 1.0F, 1.0F, 3.0F, 1.0F, 15F));
        SpellInit.BOOMING_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/booming_smite.png"),
                20, Affinity.FIRE, EffectInit.BOOMING_SMITE,
                new AttributeValuePair(Attribute.MAGNITUDE, 5.0F, 5.0F, 15.0F, 1.0F, 6.0F),
                new AttributeValuePair(Attribute.PRECISION, 1.0F, 0.0F, 3.0F, 1.0F, 10.0F));
        SpellInit.FINAL_REST_SMITE = new SmiteComponent(RLoc.create("textures/spell/component/final_rest_smite.png"),
                20, Affinity.ENDER, EffectInit.FINAL_REST_SMITE,
                new AttributeValuePair(Attribute.MAGNITUDE, 1.0F, 1.0F, 5.0F, 1.0F, 15.0F));
    }
}
