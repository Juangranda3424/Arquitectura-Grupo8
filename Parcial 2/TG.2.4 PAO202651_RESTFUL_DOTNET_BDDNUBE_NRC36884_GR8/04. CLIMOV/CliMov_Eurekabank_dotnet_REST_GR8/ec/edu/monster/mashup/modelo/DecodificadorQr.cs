using ZXing;
using ZXing.Common;

namespace ec.edu.monster.mashup.modelo;

/// <summary>
/// Lee un código QR de los píxeles de una imagen. Convertir la imagen en píxeles es de la vista; aquí solo se
/// decodifica, así que se prueba sin Android.
/// </summary>
public static class DecodificadorQr
{
    /// <param name="bgra">Píxeles de 4 bytes (azul, verde, rojo, alfa), fila por fila.</param>
    /// <returns>El texto del código, o null si la imagen no contiene un QR legible.</returns>
    public static string? Decodificar(byte[] bgra, int ancho, int alto)
    {
        var lector = new BarcodeReaderGeneric
        {
            // Un QR claro sobre fondo oscuro necesita la imagen invertida.
            Options = new DecodingOptions { PossibleFormats = [BarcodeFormat.QR_CODE], TryHarder = true },
            AutoRotate = false
        };
        lector.Options.TryInverted = true;
        return lector.Decode(new RGBLuminanceSource(bgra, ancho, alto, RGBLuminanceSource.BitmapFormat.BGRA32))?.Text;
    }
}
