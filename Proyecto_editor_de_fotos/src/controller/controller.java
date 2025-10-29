package controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Slider;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.control.Slider;
import javafx.embed.swing.SwingFXUtils;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class controller {
    @FXML
    private ImageView cargaImagen;

    @FXML
    private Slider barraBrillo;

    @FXML
    private Slider barraContraste;

    @FXML
    private Slider barraSaturacion;

    private Image imagenOriginal; // Guarda la imagen base

    //BOTON ABRIR IMAGEN
    @FXML
    void abrirArchivo(ActionEvent event) {
        FileChooser imagen = new FileChooser();
        imagen.setTitle("Escoja una imagen");
        imagen.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("IMAGENES PNG", "*.png"),
            new FileChooser.ExtensionFilter("IMAGENES JPG", "*.jpg"),
            new FileChooser.ExtensionFilter("Todos los archivos", "*.*")
        );

        File archivo = imagen.showOpenDialog(cargaImagen.getScene().getWindow());
        if (archivo != null) {
            imagenOriginal = new Image(archivo.toURI().toString());
            cargaImagen.setImage(imagenOriginal);
        } else {
            System.out.println("Error");
        }
    }

    @FXML
    void activarFiltro(ActionEvent event) {
        if (cargaImagen.getImage() != null) {
            WritableImage imagenConFiltro = new WritableImage(
                (int)cargaImagen.getImage().getWidth(),
                (int)cargaImagen.getImage().getHeight()
            );
            PixelReader leerPixel = cargaImagen.getImage().getPixelReader();
            PixelWriter pintarPixel = imagenConFiltro.getPixelWriter();

            for (int x = 0; x < (int)imagenConFiltro.getWidth(); x++) {
                for (int y = 0; y < (int)imagenConFiltro.getHeight(); y++) {
                    Color color = leerPixel.getColor(x, y);
                    double promedio = (color.getRed() + color.getGreen() + color.getBlue()) / 3;
                    pintarPixel.setColor(x, y, new Color(promedio, promedio, promedio, 1.0));
                }
            }
            cargaImagen.setImage(imagenConFiltro);
        }
    }

    @FXML
    public void initialize() {
        barraBrillo.setMin(-0.5);
        barraBrillo.setMax(0.5);
        barraBrillo.setValue(0.0);
        barraBrillo.setBlockIncrement(0.01);
        barraBrillo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (imagenOriginal == null) return; // Siempre sobre la original

            WritableImage imagenConBrillo = new WritableImage(
                (int)imagenOriginal.getWidth(),
                (int)imagenOriginal.getHeight()
            );
            PixelReader leerPixel = imagenOriginal.getPixelReader();
            PixelWriter pintarPixel = imagenConBrillo.getPixelWriter();

            // El valor del slider se asume entre -1 y 1 (puedes ajustar el rango en el FXML)
            double brillo = newVal.doubleValue();

            for (int x = 0; x < (int)imagenConBrillo.getWidth(); x++) {
                for (int y = 0; y < (int)imagenConBrillo.getHeight(); y++) {
                    Color color = leerPixel.getColor(x, y);                
                    double rojo = color.getRed() + brillo;
                    double verde = color.getGreen() + brillo;
                    double azul = color.getBlue() + brillo;

                    rojo = Math.max(0, Math.min(1, rojo));
                    verde = Math.max(0, Math.min(1, verde));
                    azul = Math.max(0, Math.min(1, azul));
                    pintarPixel.setColor(x, y, new Color(rojo, verde, azul, 1.0));
                }
            }
            cargaImagen.setImage(imagenConBrillo);
        });

        ajustarContraste();
        ajustarSaturacion();
    }

    @FXML
    public void ajustarContraste(){
        barraContraste.setMax(0.5);
        barraContraste.setMin(-0.5);
        barraContraste.setValue(0.0);
        barraContraste.setBlockIncrement(0.01);
        barraContraste.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (imagenOriginal == null) return; // Siempre sobre la original

            WritableImage imagenContraste = new WritableImage(
                (int)imagenOriginal.getWidth(),
                (int)imagenOriginal.getHeight()
            );
            PixelReader leerPixel = imagenOriginal.getPixelReader();
            PixelWriter pintarPixel = imagenContraste.getPixelWriter();

            for(int x = 0; x < (int) imagenContraste.getWidth(); x++){
                for(int y = 0; y < (int)imagenContraste.getHeight(); y++){
                    Color color = leerPixel.getColor(x, y);
                    double brillo = color.getBrightness();
                    if(brillo>=0.5){
                        double rojo = Math.max(0, Math.min(1, color.getRed() + newVal.doubleValue()));
                        double verde = Math.max(0, Math.min(1, color.getGreen() + newVal.doubleValue()));
                        double azul = Math.max(0, Math.min(1, color.getBlue() + newVal.doubleValue()));
                        pintarPixel.setColor(x, y, new Color(rojo, verde, azul, 1.0));
                    }else{
                        double rojo = Math.max(0, Math.min(1, color.getRed() - newVal.doubleValue()));
                        double verde = Math.max(0, Math.min(1, color.getGreen() - newVal.doubleValue()));
                        double azul = Math.max(0, Math.min(1, color.getBlue() - newVal.doubleValue()));
                        pintarPixel.setColor(x, y, new Color(rojo, verde, azul, 1.0));
                    }
                }
            }
            cargaImagen.setImage(imagenContraste);
        });
    }

    @FXML
    public void ajustarSaturacion(){
        barraSaturacion.setMax(1.0);
        barraSaturacion.setMin(0.0);
        barraSaturacion.setValue(1.0); // 1.0 = saturación original, 0.0 = gris
        barraSaturacion.setBlockIncrement(0.01);
        barraSaturacion.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (imagenOriginal == null) return;

            WritableImage imagenSaturada = new WritableImage(
                (int)imagenOriginal.getWidth(),
                (int)imagenOriginal.getHeight()
            );
            PixelReader leerPixel = imagenOriginal.getPixelReader();
            PixelWriter pintarPixel = imagenSaturada.getPixelWriter();

            double saturacion = newVal.doubleValue();

            for(int x = 0; x < (int)imagenSaturada.getWidth(); x++){
                for(int y = 0; y < (int)imagenSaturada.getHeight(); y++){
                    Color color = leerPixel.getColor(x, y);

                    // Luminancia estándar
                    double luminancia = 0.2126 * color.getRed() + 0.7152 * color.getGreen() + 0.0722 * color.getBlue();

                    // Interpolación entre gris y color original
                    double rojo = luminancia + (color.getRed() - luminancia) * saturacion;
                    double verde = luminancia + (color.getGreen() - luminancia) * saturacion;
                    double azul = luminancia + (color.getBlue() - luminancia) * saturacion;

                    pintarPixel.setColor(x, y, new Color(
                        Math.max(0, Math.min(1, rojo)),
                        Math.max(0, Math.min(1, verde)),
                        Math.max(0, Math.min(1, azul)),
                        1.0
                    ));
                }
            }
            cargaImagen.setImage(imagenSaturada);
        });
    }

    @FXML
    void guardarImagen(ActionEvent event) {
        Image descargaImagen = cargaImagen.getImage();
        if (descargaImagen == null) {
            System.out.println("No hay imagen para guardar.");
            return;
        }

        FileChooser ruta = new FileChooser();
        ruta.setTitle("Elija la ruta a guardar");
        ruta.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("IMAGENES JPG", "*.jpg"),
            new FileChooser.ExtensionFilter("IMAGENES PNG", "*.png"),
            new FileChooser.ExtensionFilter("TODOS LOS ARCHIVOS", "*.*")
        );

        File archivo = ruta.showSaveDialog(new Stage());
        if (archivo != null) {
            String nombre = archivo.getName().toLowerCase();
            String formato = "png"; // Por defecto

            if (nombre.endsWith(".jpg") || nombre.endsWith(".jpeg")) {
                formato = "jpg";
            } else if (nombre.endsWith(".png")) {
                formato = "png";
            } else {
                FileChooser.ExtensionFilter filtro = ruta.getSelectedExtensionFilter();
                if (filtro != null && filtro.getDescription().contains("JPG")) {
                    formato = "jpg";
                    archivo = new File(archivo.getAbsolutePath() + ".jpg");
                } else {
                    formato = "png";
                    archivo = new File(archivo.getAbsolutePath() + ".png");
                }
            }

            BufferedImage convertirImagen = SwingFXUtils.fromFXImage(descargaImagen, null);

            // Si es JPG, elimina el canal alfa
            if (formato.equals("jpg") && convertirImagen.getColorModel().hasAlpha()) {
                BufferedImage rgbImage = new BufferedImage(
                    convertirImagen.getWidth(),
                    convertirImagen.getHeight(),
                    BufferedImage.TYPE_INT_RGB
                );
                rgbImage.createGraphics().drawImage(convertirImagen, 0, 0, java.awt.Color.WHITE, null);
                convertirImagen = rgbImage;
            }

            try {
                ImageIO.write(convertirImagen, formato, archivo);
                System.out.println("Imagen guardada en: " + archivo.getAbsolutePath());
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
    }
}
