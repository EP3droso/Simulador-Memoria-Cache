import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
	

	public static String HexPraBin(String hex) {
		int dec = Integer.parseInt(hex,16);
		//o toBinaryString não coloca 0 na frente do numero em binario
		return Integer.toBinaryString(dec);
	}
	
	public static void aguardaIntervalo(float tempo) {
		int tempoInt = (int) tempo;
		/*
		try {
		    Thread.sleep(tempoInt); 
		} catch (InterruptedException e) {
		}
		*/
	}
	
	public static void main(String[] args) {
		
		int ctR=0, ctW=0, ctRM=0, ctWM=0, ctHitR=0, ctHitW=0, ctE=0;
		Scanner sc = new Scanner(System.in);
		
		
		System.out.print("Digite os valores (caminho do arquivo, politica de escrita, tamanho da linha, nro de linhas, associatividade, tempo de acesso, política de substituição, tempo de leitura): ");
		
		String caminho   = sc.next();
        int polEscrita   = sc.nextInt();
        int tamLinha     = sc.nextInt();
        int nroLinhas    = sc.nextInt();
        int assoc        = sc.nextInt();
        float tempAces   = sc.nextFloat();
        String polSubs   = sc.next();
        float tempLeit   = sc.nextFloat();
		sc.nextLine();
		float totalEnder = 51200;
		
		//Leitura do arquivo
		//String caminho =  sc.nextLine();
		//String caminho = "C:\\Users\\Eduardo\\Downloads\\0407a83c-6ddc-4409-8f45-d2d9fa1d69b4.cache"; float totalEnder = 100;
		//String caminho = "C:\\Users\\Eduardo\\Faculdade\\Trabalho Fundamentos\\testes.cache"; float totalEnder = 100;

		//String caminho = "C:\\Users\\Eduardo\\Faculdade\\Trabalho Fundamentos\\oficial.cache"; float totalEnder = 51200;
		//String caminho = "C:\\Users\\Eduardo\\Faculdade\\Trabalho Fundamentos\\oficial2.cache"; float totalEnder = 51200;

		
		
		System.out.println("Realizando as Operações da Cache, aguarde um momento :) \n");
		try(BufferedReader br = new BufferedReader(new FileReader(caminho))) {
			String linhaArq;
			
			
			Cache cache = new Cache(polEscrita,tamLinha,nroLinhas,assoc,tempAces,polSubs);
			while((linhaArq = br.readLine()) != null) {
				ctE++;
				if((((float) ctE*100.0)/totalEnder)%10.0 == 0.0  )System.out.println( (int) (( (float) ctE*100.0)/totalEnder) + "%");
				
				String linhaArqSplit[] = linhaArq.split("\\s+");
				
				String metodo = linhaArqSplit[1].toUpperCase(); 
				
				
				String enderecoBin = HexPraBin(linhaArqSplit[0]); 
				int tamEndereco = linhaArqSplit[0].length() * 4;
				
				//Adiciona 0 na frente do endereco até ficar com o tamanho correto
				while(enderecoBin.length() != tamEndereco) {
					enderecoBin = "0"+enderecoBin;
				}
							

				String tamConjStringBin = Integer.toBinaryString(nroLinhas/assoc);
				int tamConjBin = tamConjStringBin.length() - 1;
				
				//Pega quantos bits a palavra tem no endereco
				String tamPalStringBin = Integer.toBinaryString(tamLinha);
				int tamPalBin = tamPalStringBin.length() - 1;
				
				
				
				//int tamConjBin = (int)(Math.log(nroLinhas / assoc) / Math.log(2));
				//int tamPalBin  = (int)(Math.log(tamLinha) / Math.log(2));
				
				//System.out.println(tamPalBin + " " +tamConjBin + " " + tamEndereco);
				String conjString = enderecoBin.substring(tamEndereco - (tamPalBin + tamConjBin), tamEndereco-tamPalBin);
				String rotuloString = enderecoBin.substring(0,tamEndereco - (tamPalBin + tamConjBin));
				
				
				int conj;
				int rotulo;
				if(tamConjBin == 0) {
					conj=0;
				}
				else {
					conj = Integer.parseUnsignedInt(conjString,2);	
				}

				rotulo = Integer.parseUnsignedInt(rotuloString,2);
				
				
				


				
				Linha linha;
				if("R".equals(metodo)) {
					ctR++;
					if((linha = cache.procuraEnder(conj,rotulo)) != null) {
						ctHitR++;
					}
					else {
						ctRM++;
						if(cache.gravaNaCache(conj, rotulo)) ctWM++; 
					}
					
				}
				else {
					ctW++;
					if((linha = cache.procuraEnder(conj,rotulo)) != null) {
						ctHitW++;
						if(polEscrita == 1)linha.setDirty(1);
						else ctWM++; 
					}
					else {
						if(polEscrita == 0) {
							ctWM++; 
						}
						else {
							ctRM++;
					        if(cache.gravaNaCache(conj, rotulo)) ctWM++; 
					        
					        // marca a linha recém-alocada como dirty, pois é um write-allocate
					        Linha linha2 = cache.procuraEnder(conj, rotulo);
					        if(linha2 != null) {
					        	linha2.setDirty(1);
					        }
						}
						
						
						
						
					}
				}
				
				
				
			}
			
			
			//Quando acabar programa adcionar no CTWM pra cada linha da cahce que acabou com dirty bit
			
			ctWM += cache.finalizaCache();
			
			br.close();
			System.out.println("Os Parâmetros de entrada foram:");
			System.out.println("Politica de escrita: " + polEscrita + "\nTamanho da Linha: " + tamLinha + "\nnumLinhas: " + nroLinhas + "\nAssociatividade: " + assoc + "\nTempo de acesso: "+ tempAces + "ns" + "\nPolitica de Substituicao: " + polSubs + "\nTempo de Leitura Mem: " + tempLeit  + "ns");
			
			System.out.println("----------------------------------------------------------------------------");
			
			System.out.println("Total de endereços: "+ ctE + "\n" + ctR + " de Leitura\n" + ctW + " de Escrita");
			
			System.out.println("----------------------------------------------------------------------------");

			System.out.println("Total de Leituras na Mem: "+ ctRM + "\nTotal de Escritas na Mem: " + ctWM);
			
			System.out.println("----------------------------------------------------------------------------");
			
			
			float taxaAcertoCache = (float) ((((float) ctHitR+ (float) ctHitW)*100)/ (float) ctE);
			if(ctR == 0) {
				System.out.println("Taxa de acerto Escrita: Não houve leituras");
			}
			else {
				System.out.println("Taxa de acerto Leitura: "+ (float) ((ctHitR*100)/ctR) + "%" + " - " + ctHitR);
			}
			
			if(ctW == 0) {
				System.out.println("Taxa de acerto Escrita: Não houve escritas");
			}
			else {
				System.out.println("Taxa de acerto Escrita: "+ (float) ((ctHitW*100)/ctW) + "%" + " - " + ctHitW);
			}
			System.out.println("Taxa de acerto Global: "+ taxaAcertoCache + "%" + " - " + (ctHitR+ctHitW));
			
			System.out.println("----------------------------------------------------------------------------");
			
			
			System.out.println("Tempo médio de acesso da cache: "+ (float) (tempAces+((1-(taxaAcertoCache/100))*tempLeit)));
			
			
			//System.out.printf("\n\nTaxa de acerto Global: %.4f",taxaAcertoCache);
			//System.out.printf("\nTempo médio de acesso da cache: %.4f",(float) (tempAces+((1-(taxaAcertoCache/100))*tempLeit)));
			
			
		}
		catch(IOException exc){
			System.out.println("Erro ao ler o arquivo");
			System.out.println(exc);
		}
			
	}
}
