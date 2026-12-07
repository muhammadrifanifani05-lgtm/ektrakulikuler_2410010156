/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package crud;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
/**
 *
 * @author 2410010156
 */
public class crud {

    private String username ="root";
    private String password ="";
    // Laragon / XAMPP: MySQL di localhost:3306, user root, password kosong (bawaan)
    private String urlDatabase ="jdbc:mysql://localhost:3306/ekstrakurikuler_0156?useSSL=false&allowPublicKeyRetrieval=true";
    public Connection koneksidb;
    // dipakai frame untuk menampilkan data yang sudah ada (duplikasi), urut sesuai kolom tabel
    public String[] VAR_DATA=null;
    public boolean DUPLIKASIDATA=false;

    public crud(){
        try {
            Driver driverku = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driverku);
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, this.username, this.password);
            System.out.println("database terkoneksi");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, pesanKoneksi(e));
        }
    }

    public crud(String username, String password){
        try {
            Driver driverku = new com.mysql.cj.jdbc.Driver();
            DriverManager.registerDriver(driverku);
            this.koneksidb = DriverManager.getConnection(this.urlDatabase, username, password);
            System.out.println("database terkoneksi");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, pesanKoneksi(e));
        }
    }

    private String pesanKoneksi(Exception e){
        String msg = (e.getMessage() != null) ? e.getMessage() : e.toString();
        return "Gagal terhubung ke database.\n"
                + "Pastikan MySQL di Laragon (atau XAMPP) sudah Start dan database ekstrakurikuler_0156 sudah diimpor.\n\n"
                + msg;
    }

    public boolean tersambung(){
        return koneksidb != null;
    }

    // ===== pembantu: ubah isi textfield (String) menjadi tipe data kolom, kosong = NULL =====
    public static String keTeks(String teks){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        return teks.trim();
    }

    public static Integer keInteger(String teks, String nama){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nama + " harus berupa angka");
        }
    }

    public static String keEnum(String teks, String nama, String... pilihan){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        for (String p : pilihan) {
            if (p.equalsIgnoreCase(teks.trim())) {
                return p;
            }
        }
        throw new IllegalArgumentException(nama + " harus salah satu dari: " + String.join(", ", pilihan));
    }

    public static java.sql.Date keTanggal(String teks, String nama){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            // LocalDate.parse ketat: tanggal yang tidak ada (misal 2026-02-31) ditolak
            return java.sql.Date.valueOf(java.time.LocalDate.parse(teks.trim()));
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(nama + " harus berformat yyyy-MM-dd dan tanggalnya valid, contoh 2026-12-07");
        }
    }

    public static java.sql.Time keWaktu(String teks, String nama){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        try {
            // LocalTime.parse ketat: jam 25 atau menit 99 ditolak
            return java.sql.Time.valueOf(java.time.LocalTime.parse(teks.trim()));
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(nama + " harus berformat HH:mm:ss dan waktunya valid, contoh 14:00:00");
        }
    }

    public static java.sql.Timestamp keTimestamp(String teks, String nama){
        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }
        String waktu = teks.trim();
        if (waktu.length() == 10) {
            waktu = waktu + " 00:00:00";
        } else if (waktu.length() == 16) {
            waktu = waktu + ":00";
        }
        try {
            java.time.format.DateTimeFormatter format = java.time.format.DateTimeFormatter
                    .ofPattern("uuuu-MM-dd HH:mm:ss")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            return java.sql.Timestamp.valueOf(java.time.LocalDateTime.parse(waktu, format));
        } catch (java.time.format.DateTimeParseException e) {
            throw new IllegalArgumentException(nama + " harus berformat yyyy-MM-dd HH:mm:ss dan valid, contoh 2026-12-07 08:30:00");
        }
    }

    private String pesanKesalahan(Exception e){
        if (this.koneksidb == null) {
            return "tidak ada koneksi ke database, pastikan MySQL di Laragon (atau XAMPP) sudah Start";
        }
        if (e instanceof SQLException sQLException) {
            int kode = sQLException.getErrorCode();
            if (kode == 1062) {
                return "data sudah ada, tidak boleh sama\n" + sQLException.getMessage();
            }
            if (kode == 1452) {
                return "data yang dirujuk belum ada di tabel induknya, periksa kembali kode yang diisi";
            }
            if (kode == 1451) {
                return "data tidak bisa dihapus karena masih dipakai di tabel lain";
            }
        }
        return e.getMessage();
    }

    private void catatDuplikat(ResultSet data, int jumlahKolom) throws SQLException {
        this.VAR_DATA = new String[jumlahKolom];
        for (int i = 0; i < jumlahKolom; i++) {
            this.VAR_DATA[i] = data.getString(i + 1);
        }
        this.DUPLIKASIDATA = true;
    }

    // simpan: hanya kolom yang diisi yang dikirim, sisanya memakai bawaan database (NULL / default / auto increment)
    private void isiSimpan(List<String> kolom, List<Object> nilai, String nama, Object isi){
        if (isi != null) {
            kolom.add(nama);
            nilai.add(isi);
        }
    }

    // ubah: kolom yang punya nilai bawaan dilewati kalau dikosongkan, kolom lain kosong = NULL
    private void isiUbah(List<String> kolom, List<Object> nilai, String nama, Object isi, boolean lewatiJikaKosong){
        if (isi == null && lewatiJikaKosong) {
            return;
        }
        kolom.add(nama);
        nilai.add(isi);
    }

    private void simpanBaris(String tabel, List<String> kolom, List<Object> nilai) throws SQLException {
        StringBuilder sql = new StringBuilder("insert into `" + tabel + "` (");
        StringBuilder tanya = new StringBuilder();
        for (int i = 0; i < kolom.size(); i++) {
            if (i > 0) {
                sql.append(",");
                tanya.append(",");
            }
            sql.append("`").append(kolom.get(i)).append("`");
            tanya.append("?");
        }
        sql.append(") values(").append(tanya).append(")");
        PreparedStatement perintah = this.koneksidb.prepareStatement(sql.toString());
        for (int i = 0; i < nilai.size(); i++) {
            perintah.setObject(i + 1, nilai.get(i));
        }
        perintah.executeUpdate();
    }

    private void ubahBaris(String tabel, String kolomPk, Object pk, List<String> kolom, List<Object> nilai) throws SQLException {
        StringBuilder sql = new StringBuilder("UPDATE `" + tabel + "` SET ");
        for (int i = 0; i < kolom.size(); i++) {
            if (i > 0) {
                sql.append(", ");
            }
            sql.append("`").append(kolom.get(i)).append("`=?");
        }
        sql.append(" WHERE `").append(kolomPk).append("`=?");
        PreparedStatement perintah = this.koneksidb.prepareStatement(sql.toString());
        for (int i = 0; i < nilai.size(); i++) {
            perintah.setObject(i + 1, nilai.get(i));
        }
        perintah.setObject(nilai.size() + 1, pk);
        int baris = perintah.executeUpdate();
        if (baris > 0) {
            JOptionPane.showMessageDialog(null, "data berhasil diubah");
        } else {
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
        }
    }


    // ============================ TABEL USERS ============================

    public void simpanUsers(Integer idUser, String username, String password, String role, String status){
        this.DUPLIKASIDATA=false;
        try {
            if (idUser != null){
                String duplikasi="SELECT*FROM `users` WHERE `id_user`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idUser);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 5);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID User sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_user", idUser);
            isiSimpan(kolom, nilai, "username", username);
            isiSimpan(kolom, nilai, "password", password);
            isiSimpan(kolom, nilai, "role", role);
            isiSimpan(kolom, nilai, "status", status);
            simpanBaris("users", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusUsers(int idUser){
        try {
            String sqlHapus ="delete from `users` where `id_user` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idUser);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahUsers(int idUser, String username, String password, String role, String status){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "username", username, false);
            isiUbah(kolom, nilai, "password", password, false);
            isiUbah(kolom, nilai, "role", role, false);
            isiUbah(kolom, nilai, "status", status, true);
            ubahBaris("users", "id_user", idUser, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL ADMIN ============================

    public void simpanAdmin(Integer idAdmin, int idUser, String namaAdmin, String email, String noHp){
        this.DUPLIKASIDATA=false;
        try {
            if (idAdmin != null){
                String duplikasi="SELECT*FROM `admin` WHERE `id_admin`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idAdmin);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 5);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Admin sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_admin", idAdmin);
            isiSimpan(kolom, nilai, "id_user", idUser);
            isiSimpan(kolom, nilai, "nama_admin", namaAdmin);
            isiSimpan(kolom, nilai, "email", email);
            isiSimpan(kolom, nilai, "no_hp", noHp);
            simpanBaris("admin", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusAdmin(int idAdmin){
        try {
            String sqlHapus ="delete from `admin` where `id_admin` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idAdmin);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahAdmin(int idAdmin, int idUser, String namaAdmin, String email, String noHp){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_user", idUser, false);
            isiUbah(kolom, nilai, "nama_admin", namaAdmin, false);
            isiUbah(kolom, nilai, "email", email, false);
            isiUbah(kolom, nilai, "no_hp", noHp, false);
            ubahBaris("admin", "id_admin", idAdmin, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL PEMBINA ============================

    public void simpanPembina(Integer idPembina, Integer idUser, String nip, String namaPembina, String email, String noHp){
        this.DUPLIKASIDATA=false;
        try {
            if (idPembina != null){
                String duplikasi="SELECT*FROM `pembina` WHERE `id_pembina`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idPembina);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 6);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Pembina sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_pembina", idPembina);
            isiSimpan(kolom, nilai, "id_user", idUser);
            isiSimpan(kolom, nilai, "nip", nip);
            isiSimpan(kolom, nilai, "nama_pembina", namaPembina);
            isiSimpan(kolom, nilai, "email", email);
            isiSimpan(kolom, nilai, "no_hp", noHp);
            simpanBaris("pembina", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusPembina(int idPembina){
        try {
            String sqlHapus ="delete from `pembina` where `id_pembina` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idPembina);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahPembina(int idPembina, Integer idUser, String nip, String namaPembina, String email, String noHp){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_user", idUser, false);
            isiUbah(kolom, nilai, "nip", nip, false);
            isiUbah(kolom, nilai, "nama_pembina", namaPembina, false);
            isiUbah(kolom, nilai, "email", email, false);
            isiUbah(kolom, nilai, "no_hp", noHp, false);
            ubahBaris("pembina", "id_pembina", idPembina, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL SISWA ============================

    public void simpanSiswa(Integer idSiswa, int idUser, String nis, String namaSiswa, String kelas, String jenisKelamin, String noHp, String alamat){
        this.DUPLIKASIDATA=false;
        try {
            if (idSiswa != null){
                String duplikasi="SELECT*FROM `siswa` WHERE `id_siswa`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idSiswa);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 8);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Siswa sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_siswa", idSiswa);
            isiSimpan(kolom, nilai, "id_user", idUser);
            isiSimpan(kolom, nilai, "nis", nis);
            isiSimpan(kolom, nilai, "nama_siswa", namaSiswa);
            isiSimpan(kolom, nilai, "kelas", kelas);
            isiSimpan(kolom, nilai, "jenis_kelamin", jenisKelamin);
            isiSimpan(kolom, nilai, "no_hp", noHp);
            isiSimpan(kolom, nilai, "alamat", alamat);
            simpanBaris("siswa", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusSiswa(int idSiswa){
        try {
            String sqlHapus ="delete from `siswa` where `id_siswa` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idSiswa);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahSiswa(int idSiswa, int idUser, String nis, String namaSiswa, String kelas, String jenisKelamin, String noHp, String alamat){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_user", idUser, false);
            isiUbah(kolom, nilai, "nis", nis, false);
            isiUbah(kolom, nilai, "nama_siswa", namaSiswa, false);
            isiUbah(kolom, nilai, "kelas", kelas, false);
            isiUbah(kolom, nilai, "jenis_kelamin", jenisKelamin, false);
            isiUbah(kolom, nilai, "no_hp", noHp, false);
            isiUbah(kolom, nilai, "alamat", alamat, false);
            ubahBaris("siswa", "id_siswa", idSiswa, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL EKSTRAKURIKULER ============================

    public void simpanEkstrakurikuler(Integer idEkskul, int idPembina, String namaEkskul, String kategori, String hari, java.sql.Time jamMulai, java.sql.Time jamSelesai, String lokasi, Integer kuota, String deskripsi, String status){
        this.DUPLIKASIDATA=false;
        try {
            if (idEkskul != null){
                String duplikasi="SELECT*FROM `ekstrakurikuler` WHERE `id_ekskul`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idEkskul);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 11);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Ekskul sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_ekskul", idEkskul);
            isiSimpan(kolom, nilai, "id_pembina", idPembina);
            isiSimpan(kolom, nilai, "nama_ekskul", namaEkskul);
            isiSimpan(kolom, nilai, "kategori", kategori);
            isiSimpan(kolom, nilai, "hari", hari);
            isiSimpan(kolom, nilai, "jam_mulai", jamMulai);
            isiSimpan(kolom, nilai, "jam_selesai", jamSelesai);
            isiSimpan(kolom, nilai, "lokasi", lokasi);
            isiSimpan(kolom, nilai, "kuota", kuota);
            isiSimpan(kolom, nilai, "deskripsi", deskripsi);
            isiSimpan(kolom, nilai, "status", status);
            simpanBaris("ekstrakurikuler", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusEkstrakurikuler(int idEkskul){
        try {
            String sqlHapus ="delete from `ekstrakurikuler` where `id_ekskul` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idEkskul);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahEkstrakurikuler(int idEkskul, int idPembina, String namaEkskul, String kategori, String hari, java.sql.Time jamMulai, java.sql.Time jamSelesai, String lokasi, Integer kuota, String deskripsi, String status){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_pembina", idPembina, false);
            isiUbah(kolom, nilai, "nama_ekskul", namaEkskul, false);
            isiUbah(kolom, nilai, "kategori", kategori, false);
            isiUbah(kolom, nilai, "hari", hari, false);
            isiUbah(kolom, nilai, "jam_mulai", jamMulai, false);
            isiUbah(kolom, nilai, "jam_selesai", jamSelesai, false);
            isiUbah(kolom, nilai, "lokasi", lokasi, false);
            isiUbah(kolom, nilai, "kuota", kuota, true);
            isiUbah(kolom, nilai, "deskripsi", deskripsi, false);
            isiUbah(kolom, nilai, "status", status, true);
            ubahBaris("ekstrakurikuler", "id_ekskul", idEkskul, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL PENDAFTARAN ============================

    public void simpanPendaftaran(Integer idPendaftaran, int idSiswa, int idEkskul, java.sql.Date tanggalDaftar, String status, String catatan){
        this.DUPLIKASIDATA=false;
        try {
            if (idPendaftaran != null){
                String duplikasi="SELECT*FROM `pendaftaran` WHERE `id_pendaftaran`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idPendaftaran);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 6);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Pendaftaran sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_pendaftaran", idPendaftaran);
            isiSimpan(kolom, nilai, "id_siswa", idSiswa);
            isiSimpan(kolom, nilai, "id_ekskul", idEkskul);
            isiSimpan(kolom, nilai, "tanggal_daftar", tanggalDaftar);
            isiSimpan(kolom, nilai, "status", status);
            isiSimpan(kolom, nilai, "catatan", catatan);
            simpanBaris("pendaftaran", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusPendaftaran(int idPendaftaran){
        try {
            String sqlHapus ="delete from `pendaftaran` where `id_pendaftaran` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idPendaftaran);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahPendaftaran(int idPendaftaran, int idSiswa, int idEkskul, java.sql.Date tanggalDaftar, String status, String catatan){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_siswa", idSiswa, false);
            isiUbah(kolom, nilai, "id_ekskul", idEkskul, false);
            isiUbah(kolom, nilai, "tanggal_daftar", tanggalDaftar, false);
            isiUbah(kolom, nilai, "status", status, true);
            isiUbah(kolom, nilai, "catatan", catatan, false);
            ubahBaris("pendaftaran", "id_pendaftaran", idPendaftaran, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    // ============================ TABEL PEMBERITAHUAN ============================

    public void simpanPemberitahuan(Integer idPemberitahuan, int idUser, Integer idEkskul, String judul, String isi, String target, java.sql.Timestamp tanggalPublikasi){
        this.DUPLIKASIDATA=false;
        try {
            if (idPemberitahuan != null){
                String duplikasi="SELECT*FROM `pemberitahuan` WHERE `id_pemberitahuan`=?";
                PreparedStatement cekduplikasi = this.koneksidb.prepareStatement(duplikasi);
                cekduplikasi.setObject(1, idPemberitahuan);
                ResultSet data = cekduplikasi.executeQuery();
                if (data.next()){
                    catatDuplikat(data, 7);
                    JOptionPane.showMessageDialog(null, "Data duplikasi, ID Pemberitahuan sudah ada");
                    return;
                }
            }
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiSimpan(kolom, nilai, "id_pemberitahuan", idPemberitahuan);
            isiSimpan(kolom, nilai, "id_user", idUser);
            isiSimpan(kolom, nilai, "id_ekskul", idEkskul);
            isiSimpan(kolom, nilai, "judul", judul);
            isiSimpan(kolom, nilai, "isi", isi);
            isiSimpan(kolom, nilai, "target", target);
            isiSimpan(kolom, nilai, "tanggal_publikasi", tanggalPublikasi);
            simpanBaris("pemberitahuan", kolom, nilai);
            JOptionPane.showMessageDialog(null, "data berhasil disimpan");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

    public boolean hapusPemberitahuan(int idPemberitahuan){
        try {
            String sqlHapus ="delete from `pemberitahuan` where `id_pemberitahuan` = ?";

            PreparedStatement perintah = this.koneksidb.prepareStatement(sqlHapus);
            perintah.setObject(1, idPemberitahuan);
            int baris = perintah.executeUpdate();
            if (baris > 0) {
                JOptionPane.showMessageDialog(null, "data berhasil dihapus");
                return true;
            }
            JOptionPane.showMessageDialog(null, "data dengan kode tersebut tidak ditemukan");
            return false;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
            return false;
        }
    }

    public void ubahPemberitahuan(int idPemberitahuan, int idUser, Integer idEkskul, String judul, String isi, String target, java.sql.Timestamp tanggalPublikasi){
        try {
            List<String> kolom = new ArrayList<>();
            List<Object> nilai = new ArrayList<>();
            isiUbah(kolom, nilai, "id_user", idUser, false);
            isiUbah(kolom, nilai, "id_ekskul", idEkskul, false);
            isiUbah(kolom, nilai, "judul", judul, false);
            isiUbah(kolom, nilai, "isi", isi, false);
            isiUbah(kolom, nilai, "target", target, true);
            isiUbah(kolom, nilai, "tanggal_publikasi", tanggalPublikasi, true);
            ubahBaris("pemberitahuan", "id_pemberitahuan", idPemberitahuan, kolom, nilai);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, pesanKesalahan(e));
        }
    }

}
