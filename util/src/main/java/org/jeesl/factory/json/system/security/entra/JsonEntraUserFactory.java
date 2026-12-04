package org.jeesl.factory.json.system.security.entra;

import org.jeesl.model.json.system.security.entra.JsonEntraUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonEntraUserFactory
{
	final static Logger logger = LoggerFactory.getLogger(JsonEntraUserFactory.class);
	
	private JsonEntraUser json;
	
	public static JsonEntraUserFactory instance() {return new JsonEntraUserFactory();}
	private JsonEntraUserFactory()
	{
		json = JsonEntraUserFactory.build(); 
	}
	
	
	public static JsonEntraUser build() {return new JsonEntraUser();}
	
	public JsonEntraUserFactory guid(String value) {json.setGuid(value); return this;}
	public JsonEntraUserFactory email(String value) {json.setEmail(value); return this;}
	public JsonEntraUserFactory first(String value) {json.setFirstName(value); return this;}
	public JsonEntraUserFactory last(String value) {json.setLastName(value); return this;}
	public JsonEntraUser toJson() {return json;}
}