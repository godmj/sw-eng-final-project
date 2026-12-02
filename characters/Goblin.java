package characters;

import java.util.ArrayList;
import java.util.List;

import api.*;


public class Goblin extends BaseCharacter {
	
	private int sandAttackCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("모래 뿌리기", TargetType.ENEMY, sandAttackCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
	    if (index == 0) {
	        sandAttackCooldown = 3;
	        return ActionResult.attack(getName(), target.getName(), "모래 뿌리기", 0, true, false, new BasicEffect("실명", 2, 0, -30));
	    }
	    return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (sandAttackCooldown > 0) {
	        sandAttackCooldown = sandAttackCooldown -1;
	    }
	}
	public Goblin(int hp, int ap, int s) {
		super("고블린", hp, ap, s, 5, 0);
	}
	
}
