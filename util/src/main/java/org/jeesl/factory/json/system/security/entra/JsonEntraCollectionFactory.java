package org.jeesl.factory.json.system.security.entra;

import java.util.ArrayList;
import java.util.Arrays;

import org.jeesl.model.json.system.security.entra.JsonEntraCollection;
import org.jeesl.model.json.system.security.entra.JsonEntraUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class JsonEntraCollectionFactory
{
	final static Logger logger = LoggerFactory.getLogger(JsonEntraCollectionFactory.class);
	
	public static JsonEntraCollection build() {return new JsonEntraCollection();}
	public static JsonEntraCollection build(JsonEntraUser[] array)
	{
		JsonEntraCollection json = JsonEntraCollectionFactory.build();
		json.setUsers(new ArrayList<>(Arrays.asList(array)));
		return json;
	}
	
	
}