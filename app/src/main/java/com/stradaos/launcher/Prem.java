package com.stradaos.launcher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;

/**
 * Temas premium (2.24): el tema en uso y sus colores. Main pide aquí los colores y el fondo, así Aurora y Cobalto
 * comparten la barra de arriba, «Solo mapa», las transiciones y la barra de apps.
 */
final class Prem {
    private Prem() { }

    static final String[] IDS = {Aurora.ID, Cobalto.ID, Cyberpunk.ID, Anime.ID, Nature.ID, DarkAmoled.ID, Faro.ID, Carbono.ID, Cards.ID, Cockpit.ID};
    static String style = Aurora.ID;

    static boolean known(String id) { return Aurora.ID.equals(id) || Cobalto.ID.equals(id) || Cyberpunk.ID.equals(id) || Anime.ID.equals(id) || Nature.ID.equals(id) || DarkAmoled.ID.equals(id) || Faro.ID.equals(id) || Carbono.ID.equals(id) || Cards.ID.equals(id) || Cockpit.ID.equals(id); }

    /** Temas premium que se regalan a todos (lanzamiento de la 2.24). Los que vengan después se desbloquean con una donación (Fase 3). */
    static boolean free(String id) { return Aurora.ID.equals(id) || Cobalto.ID.equals(id) || Cyberpunk.ID.equals(id) || Anime.ID.equals(id) || Nature.ID.equals(id) || DarkAmoled.ID.equals(id); }
    /** Cuántos temas se desbloquean con donación. Con dos o más, la app ofrece sola el paquete de 8 USD por dos temas. */
    static int paidCount() {
        int n = 0;
        for (String id : IDS) if (!free(id)) n++;
        return n;
    }
    /** Solo para las pruebas en el emulador (gancho «paquete:1»): ver el paquete antes de que exista el segundo tema. */
    static boolean forceBundle;
    static boolean bundle() { return forceBundle || paidCount() >= 2; }
    static boolean cob() { return Cobalto.ID.equals(style); }
    static boolean cyberpunk() { return Cyberpunk.ID.equals(style); }
    static boolean anime() { return Anime.ID.equals(style); }
    static boolean nature() { return Nature.ID.equals(style); }
    static boolean darkamoled() { return DarkAmoled.ID.equals(style); }
    static boolean faro() { return Faro.ID.equals(style); }
    static boolean carb() { return Carbono.ID.equals(style); }
    static boolean cards() { return Cards.ID.equals(style); }
    static boolean cockpit() { return Cockpit.ID.equals(style); }
    /** Faro, Carbono, Premium Cards y Sport Cockpit comparten el mapa limpio y las piezas de las tarjetas. */
    static boolean faroFam() { return faro() || carb() || cards() || cockpit(); }
    /** Aurora, Cyberpunk, Anime, Naturaleza y Dark AMOLED tienen «Solo mapa» (Cobalto y Faro son fijos). */
    static boolean mapOnlyOk() { return Aurora.ID.equals(style) || cyberpunk() || anime() || nature() || darkamoled(); }

    static String name(String id) { return Cobalto.ID.equals(id) ? "Cobalto" : Cyberpunk.ID.equals(id) ? "Cyberpunk" : Anime.ID.equals(id) ? "Anime" : Nature.ID.equals(id) ? "Naturaleza" : DarkAmoled.ID.equals(id) ? "Dark AMOLED" : Faro.ID.equals(id) ? "Faro" : Carbono.ID.equals(id) ? "Carbono" : Cards.ID.equals(id) ? "Premium Cards" : Cockpit.ID.equals(id) ? "Sport Cockpit" : "Aurora"; }
    static String desc(String id) {
        if (Cockpit.ID.equals(id))
            return "Un tablero en píldora con tu color de acento: el velocímetro deportivo y el mapa redondos con el logo al medio, y la hora, el clima y la fecha en su pestaña. Desliza la píldora para agrandar el mapa o ver un video. Abajo, el reproductor con la carátula redonda y tus próximos mantenimientos (cámbialos de lado). La barra de apps va a un costado o abajo.";
        if (Cards.ID.equals(id))
            return "Tarjetas sobrias en tres columnas con tu color de acento: el reproductor alto con la carátula grande (se esconde hacia un lado y el mapa se agranda), el mapa con la ciudad, la hora en grande, el clima de los próximos días y el próximo mantenimiento con tres accesos a tus apps. La barra de apps va abajo o a un costado.";
        if (Carbono.ID.equals(id))
            return "Tarjetas limpias sobre un fondo carbón con textura y una luz suave desde abajo (o gris perla en claro). Tu vehículo en grande con el velocímetro y los dos mantenimientos más cercanos, el mapa con el reproductor y el clima flotando encima, y una barra de apps tipo píldora.";
        if (Faro.ID.equals(id))
            return "Fondo carbón (o perla en claro) con un haz de luz diagonal. A la izquierda, el velocímetro y un carro visto desde arriba que enciende los faros de noche; en el centro, el mapa integrado al fondo; a la derecha, el clima por horas y tus próximos mantenimientos, con el reproductor y la barra de apps debajo.";
        if (Cyberpunk.ID.equals(id))
            return "Fondo negro AMOLED con resplandores neón amarillo, cian y magenta, una rejilla sutil que recorre la pantalla y tarjetas translúcidas con borde amarillo neón. La barra de apps es una píldora negra con íconos neón. El mapa y la flecha de navegación van en amarillo sobre negro. La hora en grande con música, vehículo y clima arriba, el mapa a lo ancho y una barra tipo píldora. El botón «Solo mapa» agranda el mapa.";
        if (Anime.ID.equals(id))
            return "Fondo nocturno con resplandores de energía rosa neón, azul eléctrico y púrpura, líneas de velocidad y tarjetas translúcidas con borde rosa. Estética de anime de acción con mucho color y contraste. La hora en grande con música, vehículo y clima arriba, el mapa a lo ancho y una barra tipo píldora. El botón «Solo mapa» agranda el mapa.";
        if (Nature.ID.equals(id))
            return "Fondo inspirado en montañas con degradados de verde bosque, tierra y cielo al atardecer, siluetas de montañas y sol resplandeciente. Tarjetas translúcidas con borde verde tierra. La hora en grande con música, vehículo y clima arriba, el mapa a lo ancho y una barra tipo píldora. El botón «Solo mapa» agranda el mapa.";
        if (DarkAmoled.ID.equals(id))
            return "Fondo negro absoluto para pantallas OLED, con resplandor blanco tenue y texto de alto contraste. Diseño minimalista y discreto sin colores llamativos. La hora en grande con música, vehículo y clima arriba, el mapa a lo ancho y una barra tipo píldora. El botón «Solo mapa» agranda el mapa.";
        return Cobalto.ID.equals(id)
            ? "Azul noche en tres columnas: el mapa se difumina hasta el reproductor de carátula redonda, y tu vehículo muestra el velocímetro arriba, su foto en el medio y el mantenimiento abajo. La temperatura va sobre el mapa."
            : "Fondo con un arco de color difuminado y granulado, tarjetas translúcidas, la hora en grande con música, vehículo y clima arriba, el mapa a lo ancho y una barra tipo píldora. El botón «Solo mapa» agranda el mapa.";
    }

    static int base(boolean l) { return faroFam() ? Faro.base(l) : cob() ? Cobalto.base(l) : cyberpunk() ? Cyberpunk.base(l) : anime() ? Anime.base(l) : nature() ? Nature.base(l) : darkamoled() ? DarkAmoled.base(l) : Aurora.base(l); }
    static int glass(boolean l) { return faroFam() ? Faro.glass(l) : cob() ? Cobalto.glassTop(l) : cyberpunk() ? Cyberpunk.glass(l) : anime() ? Anime.glass(l) : nature() ? Nature.glass(l) : darkamoled() ? DarkAmoled.glass(l) : Aurora.glass(l); }
    static int glassEdge(boolean l) { return faroFam() ? Faro.glassEdge(l) : cob() ? Cobalto.glassEdge(l) : cyberpunk() ? Cyberpunk.glassEdge(l) : anime() ? Anime.glassEdge(l) : nature() ? Nature.glassEdge(l) : darkamoled() ? DarkAmoled.glassEdge(l) : Aurora.glassEdge(l); }
    static int pill(boolean l) { return faroFam() ? Faro.pill(l) : cob() ? Cobalto.pill(l) : cyberpunk() ? Cyberpunk.pill(l) : anime() ? Anime.pill(l) : nature() ? Nature.pill(l) : darkamoled() ? DarkAmoled.pill(l) : Aurora.pill(l); }
    static int pillEdge(boolean l) { return faroFam() ? Faro.pillEdge(l) : cob() ? Cobalto.pillEdge(l) : cyberpunk() ? Cyberpunk.pillEdge(l) : anime() ? Anime.pillEdge(l) : nature() ? Nature.pillEdge(l) : darkamoled() ? DarkAmoled.pillEdge(l) : Aurora.pillEdge(l); }
    static int pillIcon(boolean l) { return faroFam() ? Faro.pillIcon(l) : cob() ? Cobalto.pillIcon(l) : cyberpunk() ? Cyberpunk.pillIcon(l) : anime() ? Anime.pillIcon(l) : nature() ? Nature.pillIcon(l) : darkamoled() ? DarkAmoled.pillIcon(l) : Aurora.pillIcon(l); }
    static int soft(boolean l) { return faroFam() ? Faro.soft(l) : cob() ? Cobalto.soft(l) : cyberpunk() ? Cyberpunk.soft(l) : anime() ? Anime.soft(l) : nature() ? Nature.soft(l) : darkamoled() ? DarkAmoled.soft(l) : Aurora.soft(l); }
    static float mapAlpha(boolean l) { return faroFam() ? Faro.mapAlpha(l) : cob() ? Cobalto.mapAlpha(l) : cyberpunk() ? Cyberpunk.mapAlpha(l) : anime() ? Anime.mapAlpha(l) : nature() ? Nature.mapAlpha(l) : darkamoled() ? DarkAmoled.mapAlpha(l) : Aurora.mapAlpha(l); }

    /** Color de acento para la flecha y la ruta del mapa: el tono del tema activo, o 0 si no hay tema premium (se usa el acento del usuario). */
    static int navAccent(boolean l) {
        if (cyberpunk()) return Cyberpunk.NEON_YELLOW;
        if (anime()) return Anime.PINK;
        if (nature()) return Nature.GREEN;
        if (darkamoled()) return DarkAmoled.WHITE;
        return 0;
    }

    /** Filtro de color de las teselas del mapa según el tema en uso; null si el tema no lo usa (Cobalto usa difuminado en su lugar). */
    static android.graphics.ColorMatrixColorFilter mapTone(boolean l) {
        if (faroFam()) return Faro.mapTone(l);
        if (cyberpunk()) return Cyberpunk.mapTone(l);
        if (anime()) return Anime.mapTone(l);
        if (nature()) return Nature.mapTone(l);
        if (darkamoled()) return DarkAmoled.mapTone(l);
        return null;
    }

    private static Bitmap cache;
    private static String cacheKey;

    /** Fondo del tema en uso a media resolución, con grano; se guarda hasta que cambie el tamaño, el modo o el tema. */
    static Bitmap background(int w, int h, boolean light, int accent) {
        int bw = Math.max(64, w / 2), bh = Math.max(64, h / 2);
        String key = style + ":" + bw + "x" + bh + ":" + light + ":" + accent;
        if (cache != null && !cache.isRecycled() && key.equals(cacheKey)) return cache;
        Bitmap b;
        try {
            b = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888);
        } catch (Throwable e) {
            b = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888);
            b.eraseColor(base(light));
            return b;
        }
        Canvas c = new Canvas(b);
        if (cockpit()) Cockpit.paint(c, bw, bh, light, accent);
        else if (cards()) Cards.paint(c, bw, bh, light, accent);
        else if (carb()) Carbono.paint(c, bw, bh, light, accent);
        else if (faro()) Faro.paint(c, bw, bh, light, accent);
        else if (cyberpunk()) Cyberpunk.paint(c, bw, bh, light, accent);
        else if (anime()) Anime.paint(c, bw, bh, light, accent);
        else if (nature()) Nature.paint(c, bw, bh, light, accent);
        else if (darkamoled()) DarkAmoled.paint(c, bw, bh, light, accent);
        else if (cob()) Cobalto.paint(c, bw, bh, light, accent);
        else Aurora.paint(c, bw, bh, light, accent);
        if (cockpit()) Aurora.grain(b, Cockpit.grain(light));
        else if (cards()) Aurora.grain(b, Cards.grain(light));
        else if (carb()) Carbono.texture(b, light);
        else if (cyberpunk()) Cyberpunk.grid(b, light);
        else if (anime()) Anime.speedLines(b, light);
        else if (nature()) Nature.mountains(b, light);
        else if (darkamoled()) DarkAmoled.vignette(b, light);
        else if (faro()) Aurora.grain(b, Faro.grain(light)); else Aurora.grain(b, light);
        cache = b;
        cacheKey = key;
        return b;
    }
}
