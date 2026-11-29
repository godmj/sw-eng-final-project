package characters;

public class Archer extends BaseCharacter {
	public Archer() {
		super("궁수", 110, 12, 14, 20, 0);
	}
	
	public int getPriority() {
		return 1;
	}

}
