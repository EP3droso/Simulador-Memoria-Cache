import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Cache {
	private int polEscrita; // 0 -  Write-trhough   1 -  Write-back
	private int tamLinha;
	private int nroLinhas;
	private int associatividade;
	private float tempoAcesso;
	private String polSubstituicao; 
	private List<Conjunto> listaConj;
	private static int TAMLISTACONJ;  
	
	//FAZER VERIFAÇÂO DE POTENCIA DE 2 DOS CAMPOS
	
	
	public Cache(int polEscrita,int tamLinha, int nroLinhas, int associatividade,float tempoAcesso, String polSubstituicao) {
		this.polEscrita = polEscrita;
		this.tamLinha = tamLinha;
		this.nroLinhas = nroLinhas;
		this.associatividade = associatividade;
		this.tempoAcesso = tempoAcesso;
		this.polSubstituicao = polSubstituicao;
		this.TAMLISTACONJ = this.nroLinhas/this.associatividade;
		this.listaConj = new ArrayList<>(Collections.nCopies(this.TAMLISTACONJ, null));
	}
	
	public void addConjunto(Conjunto conjunto,int indexConjunto) {
		this.listaConj.set(indexConjunto,conjunto);
		
	}
	
	
	public boolean gravaNaCache(int conj, int rotulo) {
		
		Conjunto aux = this.listaConj.get(conj);
		if(aux == null) {
			aux = new Conjunto(this.getAssociatividade(),rotulo);
			this.addConjunto(aux,conj);
		}
		
		if(aux.gravaNovaLinha(rotulo, this.polSubstituicao)) {
			return true;
		}
		else {
			return false;
		}

	}
	
	
	public Linha procuraEnder(int conj, int rotulo) {
		Conjunto aux = this.listaConj.get(conj);
		
		if(aux != null) {
			return aux.procuraConjunto(rotulo);
		}
		else {
			return null;
		}
	}
	
	public int finalizaCache() {
		int numeroAumenta = 0;
		for(Conjunto conjunto : this.listaConj) {
			if(conjunto != null) {
				numeroAumenta += conjunto.finalizaCache();
			}
		}
		return numeroAumenta;
	}

	public int getPolEscrita() {
		return polEscrita;
	}
	public int getTamLinha() {
		return tamLinha;
	}
	public float getTempoAcesso() {
		return tempoAcesso;
	}
	public static int getTAMLISTACONJ() {
		return TAMLISTACONJ;
	}
	public int getNroLinhas() {
		return nroLinhas;
	}
	public int getAssociatividade() {
		return associatividade;
	}
	public String getPolSubstituicao() {
		return polSubstituicao;
	}		
	

}
