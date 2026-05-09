package com.example.catasp;

import java.io.Serializable;

public class CollectionResponse implements Serializable {
    public Endereco endereco;
    public Cronograma cronograma;

    public static class Endereco implements Serializable {
        public String logradouro;
        public String bairro;
        public String cidade;
        public String uf;
        public String cep;
    }

    public static class Cronograma implements Serializable {
        public String datas;
        public String frequencia;
        public String turno;
        public String horario;
    }
}