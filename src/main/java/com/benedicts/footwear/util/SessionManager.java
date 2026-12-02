package com.benedicts.footwear.util;

import com.benedicts.footwear.model.Buyer;
import com.benedicts.footwear.model.Person;
import com.benedicts.footwear.model.Produk;
import com.benedicts.footwear.model.Seller;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SessionManager {

    public static class CartItem {
        private final Produk produk;
        private int qty;

        public CartItem(Produk produk, int qty) {
            this.produk = produk;
            this.qty = qty;
        }

        public Produk getProduk() {
            return produk;
        }

        public int getQty() {
            return qty;
        }

        public void setQty(int qty) {
            this.qty = qty;
        }

        public float getSubtotal() {
            return produk.getHarga() * qty;
        }
    }

    private static Person currentUser;
    private static final ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private static final Map<String, CartItem> cartByKode = new LinkedHashMap<>();
    private static final IntegerProperty cartCount = new SimpleIntegerProperty(0);

    private SessionManager() {
    }

    public static void login(Person user) {
        currentUser = user;
        clearCart();
    }

    public static void updateCurrentUser(Person user) {
        currentUser = user;
    }

    public static void logout() {
        currentUser = null;
        clearCart();
    }

    public static Person getCurrentUser() {
        return currentUser;
    }

    public static boolean isBuyer() {
        return currentUser instanceof Buyer;
    }

    public static boolean isSeller() {
        return currentUser instanceof Seller;
    }

    public static Buyer getCurrentBuyer() {
        return currentUser instanceof Buyer b ? b : null;
    }

    public static Seller getCurrentSeller() {
        return currentUser instanceof Seller s ? s : null;
    }

    public static ObservableList<CartItem> getCartItems() {
        return cartItems;
    }

    public static IntegerProperty cartCountProperty() {
        return cartCount;
    }

    public static int getCartTotalQuantity() {
        return cartCount.get();
    }

    public static float getCartTotalPrice() {
        float total = 0;
        for (CartItem item : cartItems) {
            total += item.getSubtotal();
        }
        return total;
    }

    public static String addToCart(Produk produk, int qty) {
        if (produk == null) {
            return "Produk tidak valid.";
        }
        if (qty <= 0) {
            return "Jumlah harus lebih dari 0.";
        }
        CartItem existing = cartByKode.get(produk.getKode());
        int totalRequested = qty + (existing != null ? existing.getQty() : 0);
        if (totalRequested > produk.getStok()) {
            return "Stok " + produk.getNama() + " hanya tersisa " + produk.getStok() + ".";
        }
        if (existing != null) {
            existing.setQty(totalRequested);
        } else {
            CartItem item = new CartItem(produk, qty);
            cartByKode.put(produk.getKode(), item);
            cartItems.add(item);
        }
        recalcCartCount();
        return null;
    }

    public static String updateCartQty(String kode, int newQty) {
        CartItem item = cartByKode.get(kode);
        if (item == null) {
            return "Item tidak ditemukan di keranjang.";
        }
        if (newQty <= 0) {
            removeFromCart(kode);
            return null;
        }
        if (newQty > item.getProduk().getStok()) {
            return "Stok " + item.getProduk().getNama() + " hanya tersisa " + item.getProduk().getStok() + ".";
        }
        item.setQty(newQty);
        recalcCartCount();
        return null;
    }

    public static void removeFromCart(String kode) {
        CartItem removed = cartByKode.remove(kode);
        if (removed != null) {
            cartItems.remove(removed);
            recalcCartCount();
        }
    }

    public static void clearCart() {
        cartByKode.clear();
        cartItems.clear();
        recalcCartCount();
    }

    private static void recalcCartCount() {
        int sum = 0;
        for (CartItem item : cartItems) {
            sum += item.getQty();
        }
        cartCount.set(sum);
    }
}
