package characters;

import java.util.ArrayList;
import java.util.List;
import api.*;

public class Priest extends BaseCharacter {
	private int healCooldown;
	private int attackBuffCooldown;
	private int defenseBuffCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("힐", TargetType.ALLY, healCooldown == 0));
		list.add(new SkillInfo("공격 버프", TargetType.ALLY, attackBuffCooldown == 0));
		list.add(new SkillInfo("방어 버프", TargetType.ALLY, defenseBuffCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
		if (index == 0) {
			healCooldown = 2;
			int healed = target.heal(30);
			return ActionResult.heal(getName(), target.getName(), "힐", healed);
		}
		
		if (index == 1) {
			attackBuffCooldown = 4;
			if (target instanceof BaseCharacter) {
				((BaseCharacter) target).giveAttackBuff(3);
			}
			return ActionResult.attack(getName(), target.getName(), "공격 버프", 0, true, false, null);
		}
		if (index == 2) {
			defenseBuffCooldown = 4;
			if (target instanceof BaseCharacter) {
				((BaseCharacter) target).giveDefenseBuff(3);
			}
			return ActionResult.attack(getName(), target.getName(), "방어 버프", 0, true, false, null);
		}
		
		return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (healCooldown > 0) {
	        healCooldown = healCooldown -1;
	    }
	    
	    if (attackBuffCooldown > 0) {
	    	attackBuffCooldown = attackBuffCooldown -1;
	    }
	    if (defenseBuffCooldown > 0) {
	    	defenseBuffCooldown = defenseBuffCooldown -1;
	    }
	}
	
	public Priest() {
		super("사제", 120, 8, 9, 5, 0);
	}

}
