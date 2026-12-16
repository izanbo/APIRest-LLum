package com.example.apirest.electricity;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Root JSON response from the ESIOS archive 70 endpoint (PVPC hourly prices).
 */
public class EsiosResponse {

    @SerializedName("PVPC")
    private List<PvpcEntry> pvpc;

    public List<PvpcEntry> getPvpc() {
        return pvpc;
    }

    /**
     * Single hourly PVPC entry in the ESIOS JSON array.
     */
    public static class PvpcEntry {
        @SerializedName("Dia")
        private String dia;

        @SerializedName("Hora")
        private String hora;

        @SerializedName("PCB")
        private String pcb;

        @SerializedName("CYM")
        private String cym;

        public String getDia() {
            return dia;
        }

        public String getHora() {
            return hora;
        }

        public String getPcb() {
            return pcb;
        }

        public String getCym() {
            return cym;
        }
    }
}
