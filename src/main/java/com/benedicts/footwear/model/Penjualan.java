package com.benedicts.footwear.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Penjualan implements Cetak {
    private String penjualanID;
    private String waktuPenjualan;
    private ArrayList<Produk> listProduk;
    private Seller seller;
    private Buyer buyer;
    private String metodePengiriman;
    private String metodePembayaran;
    private float totalHarga;

    public Penjualan(String penjualanID, String waktuPenjualan, Seller seller, Buyer buyer,
                     String metodePengiriman, String metodePembayaran) {
        this.penjualanID = penjualanID;
        this.waktuPenjualan = waktuPenjualan;
        this.seller = seller;
        this.buyer = buyer;
        this.metodePengiriman = metodePengiriman;
        this.metodePembayaran = metodePembayaran;
        this.listProduk = new ArrayList<>();
        this.totalHarga = 0;
    }

    public void addProduk(Produk produk) {
        listProduk.add(produk);
        hitungTotalHarga();
    }

    public void addProduk(Produk produk, int qty) {
        for (int i = 0; i < qty; i++) {
            listProduk.add(produk);
        }
        hitungTotalHarga();
    }

    public float hitungTotalHarga() {
        totalHarga = 0;
        for (Produk produk : listProduk) {
            totalHarga += produk.getHarga();
        }
        return totalHarga;
    }

    public Map<String, Integer> getQtyPerKode() {
        Map<String, Integer> qtyMap = new LinkedHashMap<>();
        for (Produk produk : listProduk) {
            qtyMap.merge(produk.getKode(), 1, Integer::sum);
        }
        return qtyMap;
    }

    public Map<String, Produk> getProdukUnikMap() {
        Map<String, Produk> uniqueMap = new LinkedHashMap<>();
        for (Produk produk : listProduk) {
            uniqueMap.putIfAbsent(produk.getKode(), produk);
        }
        return uniqueMap;
    }

    public String getPenjualanID() {
        return penjualanID;
    }

    public void setPenjualanID(String penjualanID) {
        this.penjualanID = penjualanID;
    }

    public String getWaktuPenjualan() {
        return waktuPenjualan;
    }

    public void setWaktuPenjualan(String waktuPenjualan) {
        this.waktuPenjualan = waktuPenjualan;
    }

    public ArrayList<Produk> getListProduk() {
        return listProduk;
    }

    public void setListProduk(ArrayList<Produk> listProduk) {
        this.listProduk = listProduk != null ? listProduk : new ArrayList<>();
        hitungTotalHarga();
    }

    public Seller getSeller() {
        return seller;
    }

    public void setSeller(Seller seller) {
        this.seller = seller;
    }

    public Buyer getBuyer() {
        return buyer;
    }

    public void setBuyer(Buyer buyer) {
        this.buyer = buyer;
    }

    public String getMetodePengiriman() {
        return metodePengiriman;
    }

    public void setMetodePengiriman(String metodePengiriman) {
        this.metodePengiriman = metodePengiriman;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public float getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(float totalHarga) {
        this.totalHarga = totalHarga;
    }

    @Override
    public String generateStrukText() {
        Map<String, Produk> produkUnik = getProdukUnikMap();
        Map<String, Integer> jumlah = getQtyPerKode();

        StringBuilder struk = new StringBuilder();
        struk.append("========================================\n");
        struk.append("           BENEDICT'S FOOTWEAR          \n");
        struk.append("             STRUK PEMBELIAN            \n");
        struk.append("========================================\n");
        struk.append("No. Pesanan : ").append(penjualanID).append("\n");
        struk.append("Waktu       : ").append(waktuPenjualan).append("\n");
        struk.append("----------------------------------------\n");
        if (seller != null) {
            struk.append(seller.getInfo()).append("\n");
            struk.append("----------------------------------------\n");
        }
        if (buyer != null) {
            struk.append(buyer.getInfo()).append("\n");
            struk.append("----------------------------------------\n");
        }

        int nomor = 1;
        for (Produk produk : produkUnik.values()) {
            int qty = jumlah.get(produk.getKode());
            struk.append(nomor++).append(". ").append(produk.getInfo()).append("\n");
            struk.append("   ").append(qty).append(" x ").append(formatRupiah(produk.getHarga()))
                 .append(" = ").append(formatRupiah(produk.getHarga() * qty)).append("\n");
        }

        struk.append("----------------------------------------\n");
        struk.append("Pengiriman   : ").append(metodePengiriman).append("\n");
        struk.append("Pembayaran   : ").append(metodePembayaran).append("\n");
        struk.append("Total Produk : ").append(listProduk.size()).append("\n");
        struk.append("Total Bayar  : ").append(formatRupiah(totalHarga)).append("\n");
        struk.append("========================================\n");
        struk.append("Terima kasih telah berbelanja!\n");
        return struk.toString();
    }

    @Override
    public void cetakStruk() {
        String struk = generateStrukText();
        System.out.println("\n" + struk);
        try {
            Path folderStruk = Paths.get("struk");
            Files.createDirectories(folderStruk);
            String namaFile = penjualanID.replaceAll("[^a-zA-Z0-9._-]", "_") + ".txt";
            Path fileStruk = folderStruk.resolve(namaFile);
            Files.write(fileStruk, struk.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            System.err.println("Gagal menyimpan struk: " + e.getMessage());
        }
    }

    public static String formatRupiah(float nilai) {
        return "Rp " + String.format("%,.0f", nilai).replace(',', '.');
    }
}
