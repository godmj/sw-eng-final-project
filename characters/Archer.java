package characters;

import java.util.ArrayList;
import java.util.List;
import api.*;

public class Archer extends BaseCharacter {
	
	private int poisonArrowCooldown;
	private int aimedShootCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("독화살", TargetType.ENEMY, poisonArrowCooldown == 0));
		list.add(new SkillInfo("조준 사격", TargetType.ENEMY, aimedShootCooldown ==0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
	    if (index == 0) {
	        poisonArrowCooldown = 3;
	        return strike(target, ctx, "독화살", 1.0, new BasicEffect("독", 4, 3, 0));
	    }
	    if (index == 1) {
	    	aimedShootCooldown = 3;
	    	int damage = (int) (target.getMaxHp()*0.04) * 2;
	    	int actual = target.takeDamage(damage);
	    	return ActionResult.attack(getName(), target.getName(), "조준 사격", actual, true, true, null);
	    }
	    return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (poisonArrowCooldown > 0) {
	        poisonArrowCooldown = poisonArrowCooldown -1;
	    }
	    if (aimedShootCooldown > 0) {
	        aimedShootCooldown = aimedShootCooldown -1;
	    }
	}

	public Archer() {
		super("궁수", 110, 12, 14, 20, 0);
	}
	
	public int getPriority() {
		return 1;
	}

}
