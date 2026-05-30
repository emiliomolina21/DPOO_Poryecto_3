package persistencia;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class Json {

    //  ESCRIBIR
  

    public static String escribir(Object valor) {
        StringBuilder sb = new StringBuilder();
        escribirValor(sb, valor, 0);
        return sb.toString();
    }

    private static void escribirValor(StringBuilder sb, Object valor, int nivel) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof String) {
            sb.append('"').append(escapar((String) valor)).append('"');
        } else if (valor instanceof Boolean) {
            sb.append(valor.toString());
        } else if (valor instanceof Number) {
            sb.append(valor.toString());
        } else if (valor instanceof Map) {
            escribirObjeto(sb, (Map<?, ?>) valor, nivel);
        } else if (valor instanceof List) {
            escribirArreglo(sb, (List<?>) valor, nivel);
        } else {
            // cualquier otra cosa se guarda como texto
            sb.append('"').append(escapar(valor.toString())).append('"');
        }
    }

    private static void escribirObjeto(StringBuilder sb, Map<?, ?> mapa, int nivel) {
        if (mapa.isEmpty()) {
            sb.append("{}");
            return;
        }
        sb.append("{\n");
        int i = 0;
        for (Map.Entry<?, ?> e : mapa.entrySet()) {
            sangria(sb, nivel + 1);
            sb.append('"').append(escapar(e.getKey().toString())).append("\": ");
            escribirValor(sb, e.getValue(), nivel + 1);
            i++;
            if (i < mapa.size()) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sangria(sb, nivel);
        sb.append('}');
    }

    private static void escribirArreglo(StringBuilder sb, List<?> lista, int nivel) {
        if (lista.isEmpty()) {
            sb.append("[]");
            return;
        }
        sb.append("[\n");
        for (int i = 0; i < lista.size(); i++) {
            sangria(sb, nivel + 1);
            escribirValor(sb, lista.get(i), nivel + 1);
            if (i < lista.size() - 1) {
                sb.append(',');
            }
            sb.append('\n');
        }
        sangria(sb, nivel);
        sb.append(']');
    }

    private static void sangria(StringBuilder sb, int nivel) {
        for (int i = 0; i < nivel; i++) {
            sb.append("  ");
        }
    }

    private static String escapar(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') { sb.append("\\\""); }
            else if (c == '\\') { sb.append("\\\\"); }
            else if (c == '\n') { sb.append("\\n"); }
            else if (c == '\r') { sb.append("\\r"); }
            else if (c == '\t') { sb.append("\\t"); }
            else { sb.append(c); }
        }
        return sb.toString();
    }

    //  LEER

    private String texto;
    private int pos;

    private Json(String texto) {
        this.texto = texto;
        this.pos = 0;
    }

    public static Object leer(String texto) {
        Json p = new Json(texto);
        p.saltarEspacios();
        Object v = p.leerValor();
        return v;
    }

    private Object leerValor() {
        saltarEspacios();
        char c = texto.charAt(pos);
        if (c == '{') { return leerObjeto(); }
        if (c == '[') { return leerArreglo(); }
        if (c == '"') { return leerTexto(); }
        if (c == 't' || c == 'f') { return leerBooleano(); }
        if (c == 'n') { pos = pos + 4; return null; } // null
        return leerNumero();
    }

    private Map<String, Object> leerObjeto() {
        Map<String, Object> mapa = new LinkedHashMap<String, Object>();
        pos++; // {
        saltarEspacios();
        if (texto.charAt(pos) == '}') { pos++; return mapa; }
        while (true) {
            saltarEspacios();
            String clave = leerTexto();
            saltarEspacios();
            pos++; // :
            Object valor = leerValor();
            mapa.put(clave, valor);
            saltarEspacios();
            char c = texto.charAt(pos);
            pos++; // , o }
            if (c == '}') { break; }
        }
        return mapa;
    }

    private List<Object> leerArreglo() {
        List<Object> lista = new ArrayList<Object>();
        pos++; // [
        saltarEspacios();
        if (texto.charAt(pos) == ']') { pos++; return lista; }
        while (true) {
            Object valor = leerValor();
            lista.add(valor);
            saltarEspacios();
            char c = texto.charAt(pos);
            pos++; // , o ]
            if (c == ']') { break; }
        }
        return lista;
    }

    private String leerTexto() {
        StringBuilder sb = new StringBuilder();
        pos++; // comilla inicial
        while (texto.charAt(pos) != '"') {
            char c = texto.charAt(pos);
            if (c == '\\') {
                pos++;
                char e = texto.charAt(pos);
                if (e == 'n') { sb.append('\n'); }
                else if (e == 't') { sb.append('\t'); }
                else if (e == 'r') { sb.append('\r'); }
                else { sb.append(e); } // " \ /
            } else {
                sb.append(c);
            }
            pos++;
        }
        pos++; // comilla final
        return sb.toString();
    }

    private Boolean leerBooleano() {
        if (texto.charAt(pos) == 't') {
            pos = pos + 4; // true
            return Boolean.TRUE;
        }
        pos = pos + 5; // false
        return Boolean.FALSE;
    }

    private Double leerNumero() {
        int inicio = pos;
        while (pos < texto.length()) {
            char c = texto.charAt(pos);
            if ((c >= '0' && c <= '9') || c == '-' || c == '+' || c == '.' || c == 'e' || c == 'E') {
                pos++;
            } else {
                break;
            }
        }
        return Double.parseDouble(texto.substring(inicio, pos));
    }

    private void saltarEspacios() {
        while (pos < texto.length()) {
            char c = texto.charAt(pos);
            if (c == ' ' || c == '\n' || c == '\r' || c == '\t') {
                pos++;
            } else {
                break;
            }
        }
    }
}
