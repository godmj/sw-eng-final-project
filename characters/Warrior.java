package characters;

import java.util.ArrayList;
import java.util.List;
import api.*;

public class Warrior extends BaseCharacter {
	
	private int smashCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("강타", TargetType.ENEMY, smashCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
	    if (index == 0) {
	        smashCooldown = 3;
	        return strike(target, ctx, "강타", 2.0);
	    }
	    return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (smashCooldown > 0) {
	        smashCooldown = smashCooldown -1;
	    }
	}
	
	public Warrior() {
		super("전사", 200, 15, 10, 10, 5);
	}

}
