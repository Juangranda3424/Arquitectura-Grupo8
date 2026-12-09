using System.Text;
using ec.edu.monster;


var utf8 = new UTF8Encoding(encoderShouldEmitUTF8Identifier: false);
try { Console.InputEncoding = utf8; } catch (IOException) { }
try { Console.OutputEncoding = utf8; } catch (IOException) { }

try
{
    await Aplicacion.EjecutarAsync();
}
catch (EndOfStreamException)
{
    Console.WriteLine();
}
catch (Exception e)
{
    Console.Error.WriteLine("No fue posible iniciar el cliente: " + e.Message);
}
