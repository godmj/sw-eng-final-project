package characters;

import java.util.Random;
import api.*;

public class CharacterTest {

	public static void main(String[] args) {
		// TODO Auto-generated method stub
		Warrior w = new Warrior();
		Dragon d = new Dragon();
		
		ActionContext ctx = new ActionContext(0, new Random(42));
		
		ActionResult r = w.attack(d, ctx);
		System.out.println(w.getName() + "->" + d.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + d.getHp());
		
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		
		w.defend();
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		
		w.onTurnStart();
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		
		r = w.useSkill(0, d, ctx);
		System.out.println(w.getName() + "의 " + r.getActionName() + " -> " + d.getName() + " : " + r.getAmount() + "데미지, 남은HP " + d.getHp());
		
		System.out.println(w.getSkills().get(0).isUsable());
		
		w.onTurnStart();
		System.out.println(w.getSkills().get(0).isUsable());
		w.onTurnStart();
		System.out.println(w.getSkills().get(0).isUsable());
		w.onTurnStart();
		System.out.println(w.getSkills().get(0).isUsable());
		
		w.useSkill(1, w, ctx);
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		
		w.useSkill(1, w, ctx);
		w.onTurnStart();
		r = d.attack(w, ctx);
		System.out.println(d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP" + " " + w.getHp());
		
		Priest p = new Priest();
		r = p.useSkill(0, w, ctx);
		System.out.println(p.getName() + "의 " + r.getActionName() + " -> " + w.getName() + " : +" + r.getAmount() + ", 남은HP " + w.getHp());
		System.out.println(p.getSkills().get(0).isUsable());
		p.onTurnStart();
		System.out.println(p.getSkills().get(0).isUsable());
		p.onTurnStart();
		System.out.println(p.getSkills().get(0).isUsable());
		
		Archer a = new Archer();
		r = a.useSkill(0, d, ctx);
		System.out.println(a.getName() + "의 " + r.getActionName() + " -> " + d.getName() + " : " + r.getAmount() + "데미지, 상태이상 " + r.getAppliedEffect().getName() + " " + r.getAppliedEffect().getRemainingTurns() + "턴");
		
		r = d.useSkill(0, w, ctx);
		System.out.println(d.getName() + "의 " + r.getActionName() + " -> " + w.getName() + " : " + r.getAmount() + "데미지, 상태이상 " + r.getAppliedEffect().getName() + " " + r.getAppliedEffect().getRemainingTurns() + "턴");
		
		Goblin g = new Goblin(150, 12, 12);
		r = g.useSkill(0, w, ctx);
		System.out.println(g.getName() + "의 " + r.getActionName() + " -> " + w.getName() + " : " + r.getAmount() + "데미지, 상태이상 " + r.getAppliedEffect().getName() + " " + r.getAppliedEffect().getRemainingTurns() + "턴, 명중 " + r.getAppliedEffect().getHitModifier());
		
		r = a.useSkill(1, d, ctx);
		System.out.println(a.getName() + "의 " + r.getActionName() + " -> " + d.getName() + " : " + r.getAmount() + "데미지, 치명타 " + r.isCritical());
		
		r = a.useSkill(2, d, ctx);
		System.out.println(a.getName() + "의 " + r.getActionName() + " -> " + d.getName() + " : " + r.getAmount() + "데미지, 명중 " + r.isHit() + ", 치명타 " + r.isCritical());
		
		r = p.useSkill(1, w, ctx);
		r = w.attack(d, ctx);
		System.out.println("[공격 버프] " + w.getName() + "->" + d.getName() + " : " + r.getAmount() + "데미지, 남은HP " + d.getHp());

		r = p.useSkill(2, w, ctx);
		r = d.attack(w, ctx);
		System.out.println("[방어 버프] " + d.getName() + "->" + w.getName() + " : " + r.getAmount() + "데미지, 남은HP " + w.getHp());
	}

}
