package org.jeesl.model.json.util;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown=true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class JsonPagination implements Serializable
{
	public static final long serialVersionUID=1;

	@JsonProperty("totalCount")
	private Integer totalCount;
	public Integer getTotalCount() {return totalCount;}
	public void setTotalCount(Integer totalCount) {this.totalCount = totalCount;}

	@JsonProperty("firstResult")
	private Integer firstResult;
	public Integer getFirstResult() {return firstResult;}
	public void setFirstResult(Integer firstResult) {this.firstResult = firstResult;}

	@JsonProperty("maxResults")
	private Integer maxResults;
	public Integer getMaxResults() {return maxResults;}
	public void setMaxResults(Integer maxResults) {this.maxResults = maxResults;}
}
