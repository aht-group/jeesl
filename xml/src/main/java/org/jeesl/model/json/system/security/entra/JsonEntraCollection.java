package org.jeesl.model.json.system.security.entra;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;

@JsonRootName(value="azure")
@JsonIgnoreProperties(ignoreUnknown = true)
public class JsonEntraCollection implements Serializable
{
	public static final long serialVersionUID=1;

	public JsonEntraCollection() {}
	
	@JsonProperty("users")
	private List<JsonAzureUser> users;
	public List<JsonAzureUser> getUsers() {return users;}
	public void setUsers(List<JsonAzureUser> users) {this.users = users;}
	
	@JsonProperty("sharepoints")
	private List<JsonEntraSp> sharepoints;
	public List<JsonEntraSp> getSharepoints() {return sharepoints;}
	public void setSharepoints(List<JsonEntraSp> sharepoints) {this.sharepoints = sharepoints;}
	
	@JsonProperty("sharepoint")
	private JsonEntraSp sharepoint;
	public JsonEntraSp getSharepoint() {return sharepoint;}
	public void setSharepoint(JsonEntraSp sharepoint) {this.sharepoint = sharepoint;}
	
	@JsonProperty("mailboxes")
	private List<JsonEntraMailbox> mailboxes;
	public  List<JsonEntraMailbox> getMailboxes() {return mailboxes;}
	public void setMailboxes( List<JsonEntraMailbox> mailboxes) {this.mailboxes = mailboxes;}
}