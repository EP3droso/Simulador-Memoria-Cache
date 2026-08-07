
public class Linha {
	private int rotulo;
	private int dirty;
	
	public Linha(int rotulo, int dirty) {
		this.rotulo = rotulo;
		this.dirty = dirty;
	}
	
	public int getRotulo() {
		return this.rotulo;
	}
	public void setRotulo(int rotulo) {
		this.rotulo = rotulo;
	}
	public int getDirty() {
		return dirty;
	}
	public void setDirty(int dirty) {
		this.dirty = dirty;
	}
	
	
}
