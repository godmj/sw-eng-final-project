package characters;

import api.*;

public class BasicEffect implements StatusEffect {
	
	private String name;
	private int turnsLeft;
	private int damagePerTurn;
	private int hitModifier;
	
	public BasicEffect(String n, int turns, int dmg, int hit) {
		name = n;
		turnsLeft = turns;
		damagePerTurn = dmg;
		hitModifier = hit;
	}
	
	public String getName() {
		return name;
	}
	public int getRemainingTurns() {
		return turnsLeft;
	}
	public int getDamagePerTurn() {
		return damagePerTurn;
	}
	public int getHitModifier() {
		return hitModifier;
	}
	
	public void tick() {
		turnsLeft = turnsLeft - 1;
	}
	
	public void refresh(int turns) {
		turnsLeft = turns;
	}
	
	

}
