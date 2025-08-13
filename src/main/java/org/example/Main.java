package org.example;

import com.google.gson.Gson;

import java.io.BufferedReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.Scanner;
//API key access = https://exchangerate.host/dashboard
//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        Locale.setDefault(Locale.US);
        Scanner sc = new Scanner(System.in);
        System.out.println("=== Conversor de Moedas ===");
        System.out.println("Qual a moeda de origem: (Ex: BRL, USD, EUR)");
        String moedaOrigem = sc.nextLine().toUpperCase();
        System.out.println("Qual a moeda de destino: (Ex: BRL, USD, EUR)");
        String moedaDestino = sc.nextLine().toUpperCase();
        System.out.print("Digite o valor a converter: ");
        double valor = sc.nextDouble();

        double resultado = buscarConversao(valor, moedaOrigem, moedaDestino);

        System.out.printf("Resultado: %.2f %s = %.2f %s\n", valor, moedaOrigem, resultado, moedaDestino);
        sc.close();
    }

    public static double buscarConversao(Double valor, String moedaOrigem, String moedaDestino) {
        try {
            String apiKey = System.getenv("EXCHANGE_API_KEY");
            String urlStr = "https://api.exchangerate.host/convert?from=" + moedaOrigem + "&to=" + moedaDestino + "&amount=" + valor + "&access_key=" + apiKey;
            URL url = URI.create(urlStr).toURL();
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.connect();

            if (connection.getResponseCode() != 200) {
                System.out.println("Resposta da API: " + new BufferedReader(new java.io.InputStreamReader(connection.getErrorStream())).readLine());
                throw new RuntimeException("HTTP error code: " + connection.getResponseCode());
            }
            BufferedReader bufferedReader = new BufferedReader(new java.io.InputStreamReader(connection.getInputStream()));
            String jsonResponse = Util.converteJsonEmString(bufferedReader);

            Gson gson = new Gson();
            CurrencyResponse response = gson.fromJson(jsonResponse, CurrencyResponse.class);

            if (response != null && response.getResult() != null) {
                return response.getResult();
            } else {
                throw new RuntimeException("Valor convertido não encontrado para " + moedaDestino);
            }

        } catch (Exception e) {
            System.out.println("Erro ao buscar taxa: " + e.getMessage());
        }
        return 0.0;
    }
}