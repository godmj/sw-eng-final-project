package characters;

import java.util.ArrayList;
import java.util.List;
import api.*;

public class Warrior extends BaseCharacter {
	
	private int smashCooldown;
	private int weaponBlockCooldown;
	private boolean blocking;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("강타", TargetType.ENEMY, smashCooldown == 0));
		list.add(new SkillInfo("무기막기", TargetType.SELF, weaponBlockCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
	    if (index == 0) {
	        smashCooldown = 3;
	        return strike(target, ctx, "강타", 2.0);
	    }
	    
	    if (index == 1) {
	    	weaponBlockCooldown = 3;
	    	blocking = true;
	    	return ActionResult.attack(getName(), getName(), "무기막기", 0, true, false, null);
	    }
	    
	    return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (smashCooldown > 0) {
	        smashCooldown = smashCooldown -1;
	    }
	    if (weaponBlockCooldown > 0) {
	    	weaponBlockCooldown = weaponBlockCooldown -1;
	    }
	    blocking = false;
	}
	
	public int takeDamage(int amount) {
		if (blocking) {
			blocking = false;
			return 0;
		}
		return super.takeDamage(amount);
	}
	
	public Warrior() {
		super("전사", 200, 15, 10, 10, 5);
	}

}
