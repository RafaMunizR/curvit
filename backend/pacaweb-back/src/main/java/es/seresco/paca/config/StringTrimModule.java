package es.seresco.paca.config;

import java.io.IOException;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import com.fasterxml.jackson.databind.module.SimpleModule;

/**
 *   Deserializador que trimea los strings en el proceso de conversión de Json a Java Object
 */

@Component
public class StringTrimModule extends SimpleModule {
 
	private static final long serialVersionUID = -7153648945788309364L;

	public StringTrimModule() {
        addDeserializer(String.class, new StdScalarDeserializer<String>(String.class) {
        
			private static final long serialVersionUID = 3475343613260002897L;

			@Override
            public String deserialize(JsonParser jsonParser, DeserializationContext ctx) throws IOException {
                return jsonParser.getValueAsString().trim();
            }
        });
    }
}
