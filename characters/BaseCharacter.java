package characters;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import api.*;

public abstract class BaseCharacter implements Combatant {
	private String name;
	private int maxHp;
	private int currentHp;
	private int attackPower;
	private int speed;
	
	private int armor;
	private int critChance;
	
	private boolean defending;
	
	private int attackBuffTurns;
	private int defenseBuffTurns;
	
	public BaseCharacter(String n, int mh, int ap, int s, int c, int a) {
		name = n;
		maxHp = mh;
		currentHp = mh;
		attackPower = ap;
		speed = s;
		
		armor = a;
		critChance = c;
		
	}
	public String getName() {
		return name;
	}
	public int getHp() {
		return currentHp;
	}
	public int getMaxHp() {
		return maxHp;
	}
	public int getSpeed() {
		return speed;
	}
	public int getPriority() {
		return 0;
	}
	
	public boolean isAlive() {
		return currentHp > 0;
	}
	
    public int takeDamage(int amount) {
        // ① 실제로 깎일 양 정하기: amount와 currentHp 중 작은 쪽
        if(defenseBuffTurns > 0) {
        	amount = (int) (amount * 0.7);
        }
    	
    	if (defending) {
    		amount = amount / 2;
    	}
    	
    	amount = amount - armor;
    	if (amount < 1) {
    		amount = 1;
    	}
    	
    	int actual = Math.min(amount, currentHp);

        // ② HP에서 실제 양만큼 빼기
        currentHp = currentHp - actual;

        // ③ 실제 양 돌려주기
        return actual;
    }
    
    public void onTurnStart() {
        // 2단계(방어 해제), 5단계(쿨다운 감소)에서 채움
    	defending = false;
    	
    	if (attackBuffTurns > 0) {
    		attackBuffTurns = attackBuffTurns -1;
    	}
    	if (defenseBuffTurns > 0) {
    		defenseBuffTurns = defenseBuffTurns -1;
    	}
    }

    public ActionResult defend() {
    	defending = true;
        return ActionResult.defend(getName());   // 2단계에서 채움
    }

    public List<SkillInfo> getSkills() {
        return new ArrayList<>();           // 빈 목록 = 스킬 없음
    }

    public ActionResult useSkill(int index, Combatant target, ActionContext ctx) {
        return ActionResult.attack(getName(), null, "스킬", 0, false, false, null);  // 2단계에서 채움
    }
    
    public int takeTrueDamage(int amount) {
    	
    	
    	int actual = Math.min(amount, currentHp);
    	
    	currentHp = currentHp - actual;
    	
    	return actual;
    }
    
    public int heal(int amount) {
    	int actual = Math.min(amount, maxHp - currentHp);
    	
    	currentHp = currentHp + actual;
    	
    	return actual;
    }
    
    protected ActionResult strike(Combatant target, ActionContext ctx, String actionName, double multiplier) {
    	return strike(target, ctx, actionName, multiplier, null);
    }
    
    protected ActionResult strike(Combatant target, ActionContext ctx, String actionName, double multiplier, StatusEffect effect) {
		Random rand = ctx.getRandom();
        int hitChance = 90 + ctx.getHitModifier();
        boolean hit = rand.nextInt(100) < hitChance;
        
        if (!hit) {
            return ActionResult.attack(getName(), target.getName(),actionName, 0, false, false, null);
        }
        
        boolean critical = rand.nextInt(100) < critChance;
        int damage = (int) (attackPower * multiplier);
        
        if (attackBuffTurns > 0) {
        	damage = (int) (damage * 1.3);
        }
        if (critical) {
            damage = 2*damage;
        }
        
        int actual = target.takeDamage(damage);
        return ActionResult.attack(getName(), target.getName(), actionName, actual, true, critical, effect);
    }
    
    public ActionResult attack(Combatant target, ActionContext ctx) {
        
        return strike(target, ctx, "공격", 1.0);
    }
    
    public void giveAttackBuff(int turns) {
    	attackBuffTurns = turns;
    }
    public void giveDefenseBuff(int turns) {
    	defenseBuffTurns = turns;
    }
 
}
