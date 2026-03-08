package br.com.rotalucrativa.enuns;

public enum PeriodoDia {

    MANHA,
    TARDE,
    NOITE,
    MADRUGADA;

    public static PeriodoDia fromHora(int hora) {

        if (hora >= 5 && hora < 12)
            return MANHA;

        if (hora >= 12 && hora < 18)
            return TARDE;

        if (hora >= 18 && hora < 23)
            return NOITE;

        return MADRUGADA;
    }
}
