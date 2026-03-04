package org.springframework.security.web.savedrequest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;
import com.lunara.oauth.security.util.RequestUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import com.lunara.oauth.security.util.RequestUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.web.PortResolver;
import org.springframework.util.Assert;
import org.springframework.util.ObjectUtils;

import java.util.*;

/**
 * 定制的 DefaultSavedRequest
 * 主要改动：getRedirectUrl() 返回经过 RequestUtil.getFullURL() 处理的绝对 URL
 * 用于解决反向代理/网关场景下 redirect_uri 不正确的问题
 *
 * @updated 迁移 jakarta.servlet → jakarta.servlet（Spring Boot 3.x）
 */
public class DefaultSavedRequest implements SavedRequest {

	protected final Logger logger = LoggerFactory.getLogger(getClass());

	private static final String HEADER_IF_NONE_MATCH    = "If-None-Match";
	private static final String HEADER_IF_MODIFIED_SINCE = "If-Modified-Since";

	private final ArrayList<SavedCookie> cookies    = new ArrayList<>();
	private final ArrayList<Locale>      locales    = new ArrayList<>();
	private final Map<String, List<String>> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
	private final Map<String, String[]> parameters  = new TreeMap<>();

	private final String contextPath;
	private final String method;
	private final String pathInfo;
	private final String queryString;
	private final String requestURI;
	private final String requestURL;
	private final String scheme;
	private final String serverName;
	private final String servletPath;
	private final int    serverPort;

	/** 业务定制：经反向代理处理后的绝对 redirect URL */
	private final String absoluteRedirectUrl;

	public DefaultSavedRequest(HttpServletRequest request, PortResolver portResolver) {
		Assert.notNull(request, "Request required");
		Assert.notNull(portResolver, "PortResolver required");

		addCookies(request.getCookies());

		Enumeration<String> names = request.getHeaderNames();
		while (names.hasMoreElements()) {
			String name = names.nextElement();
			if (HEADER_IF_MODIFIED_SINCE.equalsIgnoreCase(name)
					|| HEADER_IF_NONE_MATCH.equalsIgnoreCase(name)) {
				continue;
			}
			Enumeration<String> values = request.getHeaders(name);
			while (values.hasMoreElements()) {
				addHeader(name, values.nextElement());
			}
		}

		addLocales(request.getLocales());
		addParameters(request.getParameterMap());

		this.method      = request.getMethod();
		this.pathInfo    = request.getPathInfo();
		this.queryString = request.getQueryString();
		this.requestURI  = request.getRequestURI();
		this.serverPort  = portResolver.getServerPort(request);
		this.requestURL  = request.getRequestURL().toString();
		this.scheme      = request.getScheme();
		this.serverName  = request.getServerName();
		this.contextPath = request.getContextPath();
		this.servletPath = request.getServletPath();

		// 业务定制：通过 RequestUtil 获取经反向代理处理的完整 URL
		this.absoluteRedirectUrl = RequestUtil.getFullURL(this);

		logger.debug("Build DefaultSavedRequest: originURL: [{}?{}], newURL: [{}]",
				this.requestURL, this.queryString, this.absoluteRedirectUrl);
	}

	private DefaultSavedRequest(Builder builder) {
		this.contextPath = builder.contextPath;
		this.method      = builder.method;
		this.pathInfo    = builder.pathInfo;
		this.queryString = builder.queryString;
		this.requestURI  = builder.requestURI;
		this.requestURL  = builder.requestURL;
		this.scheme      = builder.scheme;
		this.serverName  = builder.serverName;
		this.servletPath = builder.servletPath;
		this.serverPort  = builder.serverPort;

		this.absoluteRedirectUrl = RequestUtil.getFullURL(this);

		logger.debug("Build DefaultSavedRequest: originURL: [{}?{}], newURL: [{}]",
				this.requestURL, this.queryString, this.absoluteRedirectUrl);
	}

	// ----------------------------------------------------------------
	//  核心业务定制：返回反向代理处理后的绝对 URL
	// ----------------------------------------------------------------

	@Override
	public String getRedirectUrl() {
		return absoluteRedirectUrl;
	}

	// ----------------------------------------------------------------
	//  doesRequestMatch
	// ----------------------------------------------------------------

	public boolean doesRequestMatch(HttpServletRequest request, PortResolver portResolver) {
		if (!propertyEquals("pathInfo",    this.pathInfo,    request.getPathInfo()))    return false;
		if (!propertyEquals("queryString", this.queryString, request.getQueryString())) return false;
		if (!propertyEquals("requestURI",  this.requestURI,  request.getRequestURI()))  return false;
		if (!"GET".equals(request.getMethod()) && "GET".equals(method))                 return false;
		if (!propertyEquals("serverPort",  this.serverPort,  portResolver.getServerPort(request))) return false;
		if (!propertyEquals("requestURL",  this.requestURL,  request.getRequestURL().toString())) return false;
		if (!propertyEquals("scheme",      this.scheme,      request.getScheme()))      return false;
		if (!propertyEquals("serverName",  this.serverName,  request.getServerName()))  return false;
		if (!propertyEquals("contextPath", this.contextPath, request.getContextPath())) return false;
		return propertyEquals("servletPath", this.servletPath, request.getServletPath());
	}

	// ----------------------------------------------------------------
	//  SavedRequest 接口实现
	// ----------------------------------------------------------------

	@Override
	public List<Cookie> getCookies() {
		List<Cookie> list = new ArrayList<>(cookies.size());
		for (SavedCookie sc : cookies) list.add(sc.getCookie());
		return list;
	}

	@Override
	public Collection<String> getHeaderNames() { return headers.keySet(); }

	@Override
	public List<String> getHeaderValues(String name) {
		List<String> values = headers.get(name);
		return values != null ? values : Collections.emptyList();
	}

	@Override
	public List<Locale> getLocales() { return locales; }

	@Override
	public String getMethod() { return method; }

	@Override
	public Map<String, String[]> getParameterMap() { return parameters; }

	@Override
	public String[] getParameterValues(String name) { return parameters.get(name); }

	public Collection<String> getParameterNames() { return parameters.keySet(); }
	public String getContextPath()  { return contextPath; }
	public String getPathInfo()     { return pathInfo; }
	public String getQueryString()  { return queryString; }
	public String getRequestURI()   { return requestURI; }
	public String getRequestURL()   { return requestURL; }
	public String getScheme()       { return scheme; }
	public String getServerName()   { return serverName; }
	public int    getServerPort()   { return serverPort; }
	public String getServletPath()  { return servletPath; }

	@Override
	public String toString() {
		return "DefaultSavedRequest[" + getRedirectUrl() + "]";
	}

	// ----------------------------------------------------------------
	//  私有工具方法
	// ----------------------------------------------------------------

	private void addCookies(Cookie[] cookies) {
		if (cookies != null) {
			for (Cookie c : cookies) this.cookies.add(new SavedCookie(c));
		}
	}

	private void addHeader(String name, String value) {
		headers.computeIfAbsent(name, k -> new ArrayList<>()).add(value);
	}

	private void addLocales(Enumeration<Locale> locales) {
		while (locales.hasMoreElements()) this.locales.add(locales.nextElement());
	}

	private void addParameters(Map<String, String[]> parameters) {
		if (!ObjectUtils.isEmpty(parameters)) {
			parameters.forEach((k, v) -> {
				if (v instanceof String[]) this.parameters.put(k, v);
			});
		}
	}

	private boolean propertyEquals(String log, Object arg1, Object arg2) {
		if (arg1 == null && arg2 == null) return true;
		if (arg1 == null || arg2 == null) return false;
		return arg1.equals(arg2);
	}

	// ----------------------------------------------------------------
	//  Builder
	// ----------------------------------------------------------------

	@JsonIgnoreProperties(ignoreUnknown = true)
	@JsonPOJOBuilder(withPrefix = "set")
	public static class Builder {

		private List<SavedCookie>           cookies    = null;
		private List<Locale>                locales    = null;
		private Map<String, List<String>>   headers    = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
		private Map<String, String[]>       parameters = new TreeMap<>();
		private String contextPath;
		private String method;
		private String pathInfo;
		private String queryString;
		private String requestURI;
		private String requestURL;
		private String scheme;
		private String serverName;
		private String servletPath;
		private int    serverPort = 80;

		public Builder setCookies(List<SavedCookie> cookies)                   { this.cookies = cookies; return this; }
		public Builder setLocales(List<Locale> locales)                         { this.locales = locales; return this; }
		public Builder setHeaders(Map<String, List<String>> headers)            { this.headers.putAll(headers); return this; }
		public Builder setParameters(Map<String, String[]> parameters)          { this.parameters = parameters; return this; }
		public Builder setContextPath(String contextPath)                       { this.contextPath = contextPath; return this; }
		public Builder setMethod(String method)                                  { this.method = method; return this; }
		public Builder setPathInfo(String pathInfo)                              { this.pathInfo = pathInfo; return this; }
		public Builder setQueryString(String queryString)                       { this.queryString = queryString; return this; }
		public Builder setRequestURI(String requestURI)                         { this.requestURI = requestURI; return this; }
		public Builder setRequestURL(String requestURL)                         { this.requestURL = requestURL; return this; }
		public Builder setScheme(String scheme)                                  { this.scheme = scheme; return this; }
		public Builder setServerName(String serverName)                         { this.serverName = serverName; return this; }
		public Builder setServletPath(String servletPath)                       { this.servletPath = servletPath; return this; }
		public Builder setServerPort(int serverPort)                             { this.serverPort = serverPort; return this; }

		public DefaultSavedRequest build() {
			DefaultSavedRequest saved = new DefaultSavedRequest(this);
			if (!ObjectUtils.isEmpty(this.cookies)) {
				this.cookies.forEach(c -> saved.cookies.add(c));
			}
			if (!ObjectUtils.isEmpty(this.locales)) {
				saved.locales.addAll(this.locales);
			}
			saved.addParameters(this.parameters);
			this.headers.remove(HEADER_IF_MODIFIED_SINCE);
			this.headers.remove(HEADER_IF_NONE_MATCH);
			this.headers.forEach((name, values) ->
					values.forEach(value -> saved.addHeader(name, value))
			);
			return saved;
		}
	}
}