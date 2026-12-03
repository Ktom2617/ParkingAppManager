package code;

public class Car extends Vehicle{
    // biểu phí mặc định và biến tĩnh để tab Cài đặt chỉnh động
    public static final int GIA_NGAY_MAC_DINH = 20000;
    public static final int GIA_DEM_MAC_DINH = 30000;
    private static int giaBanNgay = GIA_NGAY_MAC_DINH;
    private static int giaBanDem = GIA_DEM_MAC_DINH;

    public Car(String bienSo){
        super (bienSo);
    }
    @Override
    public String getLoaiXe() {
        return "Ô tô";
    }

    @Override
    public int getGiaBanNgay() {
        return giaBanNgay;
    }

    @Override
    public int getGiaBanDem() {
        return giaBanDem;
    }

    // getter/setter tĩnh cho tab Cài đặt
    public static int getGiaBanNgayCauHinh() { return giaBanNgay; }
    public static void setGiaBanNgay(int gia) { giaBanNgay = gia; }
    public static int getGiaBanDemCauHinh() { return giaBanDem; }
    public static void setGiaBanDem(int gia) { giaBanDem = gia; }
}