package org.jeesl.model.json.system.security.entra;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName(value="user")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonEntraMailbox implements Serializable
{
	public static final long serialVersionUID=1;

	public JsonEntraMailbox() {}
	
	@JsonProperty("id")
	private Long id;
	public Long getId() {return id;}
	public void setId(Long id) {this.id = id;}

	@JsonProperty("email")
	public String email;
	public String getEmail() {return email;}
	public void setEmail(String email) {this.email = email;}
}