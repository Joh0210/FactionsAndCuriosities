package de.joh.fnc.common.spell.component;

import com.mna.api.affinity.Affinity;
import com.mna.api.faction.IFaction;
import com.mna.api.spells.ComponentApplicationResult;
import com.mna.api.spells.SpellPartTags;
import com.mna.api.spells.attributes.Attribute;
import com.mna.api.spells.attributes.AttributeValuePair;
import com.mna.api.spells.base.IModifiedSpellPart;
import com.mna.api.spells.parts.SpellEffect;
import com.mna.api.spells.targeting.SpellContext;
import com.mna.api.spells.targeting.SpellSource;
import com.mna.api.spells.targeting.SpellTarget;
import de.joh.fnc.api.util.FinalRestHelper;
import de.joh.fnc.common.init.FactionInit;
import net.minecraft.resources.ResourceLocation;

/**
 * Final Rest: deals no damage itself, but kills the target if its health is at or below a share of its maximum health set by the magnitude.
 * <br>Placed after a damage component of the same spell, the check happens after that damage.
 * @see FinalRestHelper
 * @author Joh0210
 */
public class FinalRestComponent extends SpellEffect {
    public FinalRestComponent(ResourceLocation guiIcon) {
        super(guiIcon, new AttributeValuePair(Attribute.MAGNITUDE, 1.0F, 1.0F, 5.0F, 1.0F, 15.0F));
    }

    @Override
    public ComponentApplicationResult ApplyEffect(SpellSource source, SpellTarget target, IModifiedSpellPart<SpellEffect> modificationData, SpellContext context) {
        if (!target.isLivingEntity()) {
            return ComponentApplicationResult.FAIL;
        }
        if (!context.getLevel().isClientSide()) {
            FinalRestHelper.apply(target.getLivingEntity(), source.getCaster(), modificationData.getValue(Attribute.MAGNITUDE));
        }
        return ComponentApplicationResult.SUCCESS;
    }

    @Override
    public Affinity getAffinity() {
        return Affinity.BLOOD;
    }

    @Override
    public float initialComplexity() {
        return 20.0F;
    }

    @Override
    public int requiredXPForRote() {
        return 500;
    }

    @Override
    public SpellPartTags getUseTag() {
        return SpellPartTags.HARMFUL;
    }

    @Override
    public IFaction getFactionRequirement() {
        return FactionInit.BLOOD_MAGE;
    }

    @Override
    public boolean targetsBlocks() {
        return false;
    }
}
