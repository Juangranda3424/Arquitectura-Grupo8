using Microsoft.AspNetCore.Mvc.Rendering;
using Microsoft.AspNetCore.Mvc.Routing;
using Microsoft.AspNetCore.Mvc.ViewFeatures;
using Microsoft.AspNetCore.Razor.TagHelpers;

namespace ec.edu.monster.vista.componentes;

/// <summary>
/// Botón secundario «Cerrar sesión», de ancho completo y separado 32 del bloque anterior (CLIENT_STYLES_DOTNET.md §5.7).
/// Es un <c>POST /logout</c> con token anti-falsificación. Va en toda pantalla protegida que ofrezca salir.
/// </summary>
[HtmlTargetElement("ui-cerrar-sesion", TagStructure = TagStructure.WithoutEndTag)]
public class UiCerrarSesionTagHelper(IHtmlGenerator generador, IUrlHelperFactory fabricaUrl) : TagHelper
{
    [ViewContext, HtmlAttributeNotBound]
    public ViewContext ViewContext { get; set; } = null!;

    public override void Process(TagHelperContext contexto, TagHelperOutput salida)
    {
        var boton = new TagBuilder("button");
        boton.AddCssClass("boton boton--secundario boton--ancho");
        boton.Attributes["type"] = "submit";
        boton.InnerHtml.Append(Textos.CerrarSesion);

        salida.TagName = "form";
        salida.TagMode = TagMode.StartTagAndEndTag;
        salida.Attributes.SetAttribute("class", "acciones-salida");
        salida.Attributes.SetAttribute("method", "post");
        salida.Attributes.SetAttribute("action", fabricaUrl.GetUrlHelper(ViewContext).Content("~/logout"));
        salida.Attributes.SetAttribute("data-ocupable", "");
        salida.Content.AppendHtml(boton);
        salida.Content.AppendHtml(generador.GenerateAntiforgery(ViewContext));
    }
}
