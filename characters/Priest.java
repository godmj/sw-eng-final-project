package characters;

import java.util.ArrayList;
import java.util.List;
import api.*;

public class Priest extends BaseCharacter {
	private int healCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("힐", TargetType.ALLY, healCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
		if (index == 0) {
			healCooldown = 2;
			int healed = target.heal(30);
			return ActionResult.heal(getName(), target.getName(), "힐", healed);
		}
		return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (healCooldown > 0) {
	        healCooldown = healCooldown -1;
	    }
	}
	
	public Priest() {
		super("사제", 120, 8, 9, 5, 0);
	}

}
