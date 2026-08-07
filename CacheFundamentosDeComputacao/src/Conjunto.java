import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class Conjunto {
	private List<Linha> listaLinhas;
	public int tam;
	private int[] pilhaHistorico; // A ideia da pilha de historicos e ser um rank onde vai se rankeando os N elementos da pilha de 0 até N-1 e retira-se no LRU aquele de menor rank
	                              //tudo começa com 0, dai ao visitar um endereço ele coloca N-1 e atualiza o resto que é maior que 1 a baixar 1
	
	public Conjunto(int TAM) {
		this.tam = TAM;
		listaLinhas = new ArrayList<>();
		this.pilhaHistorico = new int[TAM];
		Arrays.fill(this.pilhaHistorico, -1);
	}
	
	
	public Conjunto(int TAM, int rotuloLinha) {
		this(TAM);
		this.gravaNovaLinha(rotuloLinha, null);
	}
	
	
	
	public Linha procuraConjunto(int rotulo) {
		for(Linha aux : this.listaLinhas) {
			if(rotulo == aux.getRotulo()) {
				this.atualizaPilhaHist(this.listaLinhas.indexOf(aux));
				return aux;
			}
		}
		return null;
	}
	
	public void atualizaPilhaHist(int index) {
	    for(int i = 0; i < this.tam; i++) {
	        if(this.pilhaHistorico[i] > 0) {
	            this.pilhaHistorico[i]--;
	        }
	    }
	    this.pilhaHistorico[index] = this.tam - 1;
	}
	
	public boolean gravaNovaLinha(int rotulo, String polSubstituicao) {
		//INDEX de onde vai ser colocado a linha 
		int[] retorno = new int[2];
		retorno[0] = -1;
		retorno[1] = 0;
		
		if(this.listaLinhas.size() == this.tam) {
			retorno = this.politicaSubst(polSubstituicao);
			
		}
		
		Linha linha = new Linha(rotulo,0);
		this.addLinha(linha,retorno[0]);
		return (retorno[1] == 1);
			
	}
	
	private void addLinha(Linha linha,int index) {
		//Se for -1 ele só esta adicionando, mas se for diferente significa que esta substituido
		if(index == -1) {
			this.listaLinhas.add(linha);
		}
		else {
			this.listaLinhas.set(index,linha);
		}
		this.atualizaPilhaHist(this.listaLinhas.indexOf(linha));
	}
	
	private int verificaDirtyBit(int index) {
		return this.listaLinhas.get(index).getDirty();
	}
	
	
	public int[] politicaSubst(String polSubstituicao) {
		int indexRetirado=0;
		int[] retorno = new int[2];
		if("LRU".equals(polSubstituicao)) {
			int menor=this.tam;
			for(int i=0;i<this.tam;i++) {
				if(this.pilhaHistorico[i] < menor) {
					indexRetirado = i;
					menor = this.pilhaHistorico[i];
				}
			}
		}
		
		else {
			Random gerador = new Random();
			indexRetirado = gerador.nextInt(this.tam);
		}
		
		retorno[1] = verificaDirtyBit(indexRetirado);
		///this.listaLinhas.remove(indexRetirado);
		retorno[0] = indexRetirado;
		return retorno;
	}
	
	@Override
	public String toString() {
		return "Conjunto [listLinhas=" + listaLinhas + "]";
	}
	
	public int finalizaCache() {
		int numeroAumenta = 0;
		for(Linha linha : this.listaLinhas) {
			if(linha.getDirty() == 1) {
				numeroAumenta++;
			}
		}
		return numeroAumenta;
	}
}
