package com.agrotec.app.presentation.ui;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.agrotec.app.R;

/**
 * Activity encargada de presentar el marco legal, términos de servicio,
 * licencias propietarias, soporte y firmas de derechos de autor de Agrotec.
 * Protegido bajo las leyes de propiedad intelectual y firmado por el autor principal.
 */
public class SupportActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support);

        TextView tvLicenseContent = findViewById(R.id.tvLicenseContent);
        TextView tvTermsContent = findViewById(R.id.tvTermsContent);
        TextView tvFaqContent = findViewById(R.id.tvFaqContent);

        // 1. Licencia Propietaria de Código Cerrado
        String licenseText = "ESTE SOFTWARE SE SUMINISTRA BAJO UNA LICENCIA COMERCIAL CERRADA Y ESTRICTAMENTE PRIVADA.\n\n"
                + "Queda terminantemente prohibida la reproducción, modificación, distribución, ingeniería inversa, descompilación "
                + "o cualquier intento de extracción del código fuente de esta APK sin el consentimiento expreso y por escrito del autor legal.\n\n"
                + "Todo el código de inferencia local con TensorFlow Lite (TFLite), la lógica del despachador de sincronización en segundo plano con "
                + "WorkManager, y la base de datos local Room son propiedad intelectual exclusiva de:\n"
                + "👉 TRANQUILINO MBA NCOGO ANDEME\n\n"
                + "Cualquier infracción será perseguida y sancionada penal y civilmente bajo los tratados internacionales de propiedad intelectual y copyright.";

        // 2. Términos y Condiciones Offline-First
        String termsText = "Al utilizar la aplicación móvil B2B Agrotec, usted acepta los siguientes términos:\n\n"
                + "1. FUNCIONAMIENTO OFFLINE: Esta aplicación está diseñada para operar al 100% en zonas rurales sin señal. "
                + "Los reportes se persisten localmente de manera segura en una base de datos Room (SQLite).\n\n"
                + "2. SINCRONIZACIÓN AUTOMÁTICA: Los datos se transmitirán automáticamente al servidor Spring Boot una vez que el dispositivo "
                + "tenga acceso a una conexión estable mediante WorkManager.\n\n"
                + "3. INTEGRIDAD DE DATOS: El usuario es responsable de no desinstalar la aplicación ni borrar su caché antes de que el indicador "
                + "muestre que todos los reportes están en estado 'SYNCED' para evitar pérdidas de datos en campo.\n\n"
                + "4. GARANTÍA: La inferencia proporcionada por el clasificador local TFLite sirve como asistencia técnica de campo y no reemplaza "
                + "el diagnóstico y supervisión fitosanitaria profesional en sitio.";

        // 3. Ayuda y FAQs
        String faqText = "P: ¿Cómo funciona el diagnóstico sin cobertura de Internet?\n"
                + "R: Agrotec cuenta con un motor TensorFlow Lite embebido. El frame de la cámara se analiza a nivel de hardware local sin mandar la imagen a ningún servidor externo, asegurando latencia cero.\n\n"
                + "P: ¿Qué significa el estado PENDING en mi inspección?\n"
                + "R: Significa que la inspección fue guardada localmente de forma exitosa y está en cola de espera. WorkManager se encargará de subirla automáticamente en lote cuando recuperes señal.\n\n"
                + "P: ¿Puedo cerrar la aplicación mientras se sincronizan los datos?\n"
                + "R: Sí, la sincronización se realiza a través de un servicio del sistema integrado con WorkManager, el cual funciona incluso si la aplicación está cerrada o el dispositivo se reinicia.";

        tvLicenseContent.setText(licenseText);
        tvTermsContent.setText(termsText);
        tvFaqContent.setText(faqText);
    }
}
