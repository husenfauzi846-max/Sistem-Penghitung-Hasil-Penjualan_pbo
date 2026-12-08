package com.mycompany.sistempenghitunghasilpenjualan;

public class Kasir extends Pengguna {
    private static final long serialVersionUID = 1L;

    private String shift;

    public Kasir(String idPengguna, String namaLengkap, String username, String shift) {
        super(idPengguna, namaLengkap, username);
        this.shift = (shift == null || shift.isBlank()) ? "Reguler" : shift.trim();
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        if (shift != null && !shift.isBlank()) {
            this.shift = shift.trim();
        }
    }

    @Override
    public String getPeran() {
        return "Kasir";
    }

    @Override
    public String getInfoSesi() {
        return "Shift: " + shift;
    }
}