package org.jeesl.model.json.system.security.collection;

import java.io.Serializable;
import java.util.List;

import org.jeesl.model.json.system.security.JsonSecurityPage;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName(value="pages")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonSecurityPageCollection implements Serializable
{
	public static final long serialVersionUID=1;

	@JsonProperty("list")
	private List<JsonSecurityPage> list;
	public List<JsonSecurityPage> getList() {return list;}
	public void setList(List<JsonSecurityPage> pages) {this.list = pages;}
}