package entidades;

public class CatalogoAlmacen {
    private int idCatalogo;
    private String codigoMaterial;
    private String unidadMedida;
    private int stockMinimo;
    private int stockMaxima;

    public CatalogoAlmacen() {
    }

    public int getIdCatalogo() {
        return idCatalogo;
    }

    public void setIdCatalogo(int idCatalogo) {
        this.idCatalogo = idCatalogo;
    }

    public String getCodigoMaterial() {
        return codigoMaterial;
    }

    public void setCodigoMaterial(String codigoMaterial) {
        this.codigoMaterial = codigoMaterial;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public int getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(int stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public int getStockMaxima() {
        return stockMaxima;
    }

    public void setStockMaxima(int stockMaxima) {
        this.stockMaxima = stockMaxima;
    }
}
