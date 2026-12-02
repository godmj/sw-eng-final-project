package characters;


import java.util.ArrayList;
import java.util.List;
import api.*;


public class Dragon extends BaseCharacter {
	

	private int flameBreathCooldown;
	
	public List<SkillInfo> getSkills() {
		List<SkillInfo> list = new ArrayList<>();
		list.add(new SkillInfo("화염 숨결", TargetType.ENEMY, flameBreathCooldown == 0));
		return list;
	}
	
	public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
	    if (index == 0) {
	        flameBreathCooldown = 3;
	        return strike(target, ctx, "화염 숨결", 1.5, new BasicEffect("화상", 3, 5, 0));
	    }
	    return super.useSkill(index, target, ctx);
	}
	
	public void onTurnStart() {
	    super.onTurnStart();
	    if (flameBreathCooldown > 0) {
	        flameBreathCooldown = flameBreathCooldown -1;
	    }
	}
	public Dragon() {
		super("드래곤", 500, 25, 8, 5, 0);
	}

}
