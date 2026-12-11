package data.dao;

import data.impl.AddressImpl;
import data.impl.AdminImpl;
import data.impl.CategoryImpl;
import data.impl.ChatImpl;
import data.impl.ContentImpl;
import data.impl.OrderImpl;
import data.impl.ProductImpl;
import data.impl.ShipperImpl;
import data.impl.SliderImpl;
import data.impl.SupplierImpl;
import data.impl.UserImpl;
import data.impl.VariantImpl;

public class Database {
    public static CategoryDao getCategoryDao() { return new CategoryImpl(); }
    public static ProductDao getProductDao() { return new ProductImpl(); }
    public static UserDao getUserDao() { return new UserImpl(); }
    public static OrderDao getOrderDao() { return new OrderImpl(); }
    public static ContentDao getContentDao() { return new ContentImpl(); }
    public static SliderDao getSliderDao() { return new SliderImpl(); }
    public static VariantDao getVariantDao() { return new VariantImpl(); }
    public static AddressDao getAddressDao() { return new AddressImpl(); }
    public static SupplierDao getSupplierDao() { return new SupplierImpl(); }
    public static ShipperDao getShipperDao() { return new ShipperImpl(); }
    public static AdminDao getAdminDao() { return new AdminImpl(); }
    public static ChatDao getChatDao() { return new ChatImpl(); }
}
