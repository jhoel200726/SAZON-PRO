package edu.uio.sazonpro.soap;

import edu.uio.sazonpro.reserva.dto.ReservaRequest;
import edu.uio.sazonpro.reserva.service.ReservaService;
import edu.uio.sazonpro.shared.util.ValidadorDto;
import edu.uio.sazonpro.shared.exception.ConflictoException;
import edu.uio.sazonpro.shared.exception.RecursoNoEncontradoException;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;

/** SOAP 1.1 del sistema externo: ConsultarReserva y RegistrarReserva. Usa el mismo ReservaService que la web. */
public class SoapReservaServlet extends HttpServlet {
    static final String NS = "http://sazonpro.uio.edu/reservas";
    static final String ENV = "http://schemas.xmlsoap.org/soap/envelope/";
    private final ReservaService service;
    
    public SoapReservaServlet(ReservaService service) {
        this.service = service;
    }

    private void cabeceras(HttpServletRequest req, HttpServletResponse res) {
        String o = req.getHeader("Origin");
        if (o != null && (o.startsWith("http://localhost:") || o.startsWith("http://127.0.0.1:"))) {
            res.setHeader("Access-Control-Allow-Origin", o);
        }
        res.setHeader("Access-Control-Allow-Headers", "Content-Type, SOAPAction");
        res.setContentType("text/xml;charset=UTF-8");
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse res) {
        cabeceras(req, res);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        cabeceras(req, res);
        res.getWriter().write(wsdl(req.getRequestURL().toString()));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        cabeceras(req, res);
        if (!java.net.InetAddress.getByName(req.getRemoteAddr()).isLoopbackAddress()) {
            res.sendError(403);
            return;
        }
        try {
            var f = DocumentBuilderFactory.newInstance();
            f.setNamespaceAware(true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            Document d = f.newDocumentBuilder().parse(req.getInputStream());
            if (d.getElementsByTagNameNS(NS, "ConsultarReserva").getLength() > 0) {
                var x = service.obtenerPorCodigo(v(d, "codigo")); // datos reales de MySQL, mismo Service que REST
                responder(res, "ConsultarReserva", e("fechaHora", x.fechaHora()) + e("estado", x.estado()) + e("cliente", x.clienteNombre()) + e("mesa", x.mesaNumero()) + e("personas", x.personas()));
            } else if (d.getElementsByTagNameNS(NS, "RegistrarReserva").getLength() > 0) {
                String fecha = v(d, "fechaHora");
                ReservaRequest req2 = new ReservaRequest(fecha == null ? null : LocalDateTime.parse(fecha),
                        numero(v(d, "personas"), "personas") == null ? null : numero(v(d, "personas"), "personas").intValue(),
                        "Sistema externo", "PENDIENTE", numero(v(d, "clienteId"), "clienteId"), numero(v(d, "mesaId"), "mesaId"));
                ValidadorDto.validar(req2); // mismas reglas Bean Validation que REST
                var x = service.registrarReservaExterna(req2);
                responder(res, "RegistrarReserva", e("codigo", x.codigo()));
            } else {
                throw new IllegalArgumentException("Operación desconocida");
            }
        } catch (IllegalArgumentException | DateTimeParseException | ConflictoException
                 | RecursoNoEncontradoException ex) {
            fault(res, "Client", ex.getMessage());
        } catch (Exception ex) {
            log("Error SOAP", ex);
            fault(res, "Server", "Error interno o XML mal formado");
        }
    }

    private Long numero(String texto, String campo) {
        if (texto == null || texto.isBlank()) return null;
        try { return Long.valueOf(texto.trim()); }
        catch (NumberFormatException ex) { throw new IllegalArgumentException(campo + " debe ser numérico"); }
    }

    private String v(Document d, String n) {
        var l = d.getElementsByTagNameNS("*", n);
        return l.getLength() == 0 ? null : l.item(0).getTextContent().trim();
    }

    private String e(String n, Object val) {
        String s = String.valueOf(val).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<n:" + n + ">" + s + "</n:" + n + ">";
    }

    private void responder(HttpServletResponse res, String op, String cuerpo) throws IOException {
        res.getWriter().write("<s:Envelope xmlns:s=\"" + ENV + "\"><s:Body><n:" + op + "Response xmlns:n=\"" + NS
                + "\">" + cuerpo + "</n:" + op + "Response></s:Body></s:Envelope>");
    }

    private void fault(HttpServletResponse res, String tipo, String msg) throws IOException {
        res.setStatus(500);
        String m = String.valueOf(msg).replace("&", "&amp;").replace("<", "&lt;");
        res.getWriter().write("<s:Envelope xmlns:s=\"" + ENV + "\"><s:Body><s:Fault><faultcode>s:" + tipo
                + "</faultcode><faultstring>" + m + "</faultstring></s:Fault></s:Body></s:Envelope>");
    }

    private String wsdl(String url) {
        return """
<definitions targetNamespace="%1$s" xmlns="http://schemas.xmlsoap.org/wsdl/" xmlns:tns="%1$s" xmlns:xsd="http://www.w3.org/2001/XMLSchema" xmlns:soap="http://schemas.xmlsoap.org/wsdl/soap/">
<types><xsd:schema targetNamespace="%1$s" elementFormDefault="qualified">
<xsd:element name="ConsultarReserva"><xsd:complexType><xsd:sequence><xsd:element name="codigo" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element><xsd:element name="ConsultarReservaResponse"><xsd:complexType><xsd:sequence><xsd:element name="fechaHora" type="xsd:string"/><xsd:element name="estado" type="xsd:string"/><xsd:element name="cliente" type="xsd:string"/><xsd:element name="mesa" type="xsd:string"/><xsd:element name="personas" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element>
<xsd:element name="RegistrarReserva"><xsd:complexType><xsd:sequence><xsd:element name="fechaHora" type="xsd:string"/><xsd:element name="personas" type="xsd:string"/><xsd:element name="clienteId" type="xsd:string"/><xsd:element name="mesaId" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element><xsd:element name="RegistrarReservaResponse"><xsd:complexType><xsd:sequence><xsd:element name="codigo" type="xsd:string"/></xsd:sequence></xsd:complexType></xsd:element>
</xsd:schema></types>
<message name="ConsultarReservaIn"><part name="parameters" element="tns:ConsultarReserva"/></message><message name="ConsultarReservaOut"><part name="parameters" element="tns:ConsultarReservaResponse"/></message>
<message name="RegistrarReservaIn"><part name="parameters" element="tns:RegistrarReserva"/></message><message name="RegistrarReservaOut"><part name="parameters" element="tns:RegistrarReservaResponse"/></message>
<portType name="ReservaPort">
<operation name="ConsultarReserva"><input message="tns:ConsultarReservaIn"/><output message="tns:ConsultarReservaOut"/></operation>
<operation name="RegistrarReserva"><input message="tns:RegistrarReservaIn"/><output message="tns:RegistrarReservaOut"/></operation>
</portType>
<binding name="ReservaBinding" type="tns:ReservaPort"><soap:binding style="document" transport="http://schemas.xmlsoap.org/soap/http"/>
<operation name="ConsultarReserva"><soap:operation soapAction=""/><input><soap:body use="literal"/></input><output><soap:body use="literal"/></output></operation>
<operation name="RegistrarReserva"><soap:operation soapAction=""/><input><soap:body use="literal"/></input><output><soap:body use="literal"/></output></operation>
</binding><service name="ReservaService"><port name="ReservaPort" binding="tns:ReservaBinding"><soap:address location="%2$s"/></port></service></definitions>""".formatted(NS, url);
    }
}
