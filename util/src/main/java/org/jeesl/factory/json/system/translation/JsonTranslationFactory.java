package org.jeesl.factory.json.system.translation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.apache.commons.collections4.ListUtils;
import org.jeesl.interfaces.model.io.label.entity.JeeslRevisionAttribute;
import org.jeesl.interfaces.model.io.label.entity.JeeslRevisionEntity;
import org.jeesl.interfaces.model.system.locale.JeeslLang;
import org.jeesl.model.json.io.label.JsonTranslation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonTranslationFactory <RE extends JeeslRevisionEntity<?,?,?,?,RA,?>, RA extends JeeslRevisionAttribute<?,?,RE,?,?>>
{
	final static Logger logger = LoggerFactory.getLogger(JsonTranslationFactory.class);
	
	private final String localeCode;
	
	public static <RE extends JeeslRevisionEntity<?,?,?,?,RA,?>, RA extends JeeslRevisionAttribute<?,?,RE,?,?>>
		JsonTranslationFactory<RE,RA> instance(String localeCode) {return new JsonTranslationFactory<>(localeCode);}
	
	private JsonTranslationFactory(String localeCode)
	{
		this.localeCode=localeCode;
	}
	
	public static <E extends Enum<E>> JsonTranslation build(Class<?> c, E attribute, String xpath, String filterBy)
	{
		JsonTranslation json = build(c,attribute,xpath);
		json.setFilterBy(filterBy);
		return json;
	}
	
	public static <E extends Enum<E>> JsonTranslation build(Class<?> c, E attribute, String xpath)
	{
		JsonTranslation json = new JsonTranslation();
		json.setEntity(c.getSimpleName());
		if(attribute!=null) {json.setCode(attribute.toString());}
		json.setXpath(xpath);
		return json;
	}
	
	public static JsonTranslation build() {return new JsonTranslation();}
	public static <E extends Enum<E>> JsonTranslation build(E code, String label) {return build(code.toString(),label);}
	public static JsonTranslation build(String code, String label)
	{
		JsonTranslation json = JsonTranslationFactory.build();
		json.setCode(code);
		json.setLabel(label);
		return json;
	}
	
	public List<JsonTranslation> labels(RE entity)
	{
		List<JsonTranslation> list = new ArrayList<>();
		if(Objects.isNull(entity)) {return list;}
		for(RA attribute : ListUtils.emptyIfNull(entity.getAttributes()))
		{
			if(attribute==null || attribute.getCode()==null) {continue;}
			JeeslLang lang = this.lang(attribute);
			
			if(lang==null || lang.getLang()==null || lang.getLang().trim().isEmpty())
			{
				logger.debug("No label text for {}.{} in locale {}",entity.getCode(),attribute.getCode(),localeCode);
				continue;
			}
			list.add(JsonTranslationFactory.build(attribute.getCode(),lang.getLang().trim()));
		}
		return list;
	}
	
	private JeeslLang lang(RA attribute)
	{
		Map<String,? extends JeeslLang> name = attribute.getName();
		if(name==null) {return null;}
		return name.get(localeCode);
	}
}