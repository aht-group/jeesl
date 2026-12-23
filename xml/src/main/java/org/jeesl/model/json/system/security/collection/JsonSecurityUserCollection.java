package org.jeesl.model.json.system.security.collection;

import java.io.Serializable;
import java.util.List;

import org.jeesl.model.json.system.security.JsonSecurityUser;
import org.jeesl.model.json.util.JsonPagination;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonIgnoreProperties(ignoreUnknown=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonRootName(value="users")
public class JsonSecurityUserCollection implements Serializable
{
	public static final long serialVersionUID=1;
	
	@JsonProperty("users")
	private List<JsonSecurityUser> users;
	public List<JsonSecurityUser> getUsers() {return users;}
	public void setUsers(List<JsonSecurityUser> users) {this.users = users;}
	
	@JsonProperty("pagination")
	private JsonPagination pagination;
	public JsonPagination getPagination() {return pagination;}
	public void setPagination(JsonPagination pagination) {this.pagination = pagination;}
}
