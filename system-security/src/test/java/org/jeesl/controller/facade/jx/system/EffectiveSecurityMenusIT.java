package org.jeesl.controller.facade.jx.system;

import java.util.ArrayList;
import java.util.List;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

import org.jeesl.api.facade.system.JeeslSecurityFacade;
import org.jeesl.factory.builder.system.SecurityFactoryBuilder;
import org.jeesl.model.ejb.io.locale.IoDescription;
import org.jeesl.model.ejb.io.locale.IoLang;
import org.jeesl.model.ejb.system.security.SecurityCategory;
import org.jeesl.model.ejb.system.security.access.SecurityRole;
import org.jeesl.model.ejb.system.security.access.SecurityUsecase;
import org.jeesl.model.ejb.system.security.context.SecurityContext;
import org.jeesl.model.ejb.system.security.context.SecurityMenu;
import org.jeesl.model.ejb.system.security.page.SecurityAction;
import org.jeesl.model.ejb.system.security.page.SecurityTemplate;
import org.jeesl.model.ejb.system.security.page.SecurityView;
import org.jeesl.model.ejb.system.security.user.SecurityTestUser;
import org.jeesl.util.query.ejb.system.EjbSecurityQuery;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Integration check of the effective security menus against an in-memory database. It needs a database and is
 * therefore no test program of ADR-0003; run it explicitly with
 * {@code mvn -o -pl system-security test -Dtest=EffectiveSecurityMenusIT}.
 */
public class EffectiveSecurityMenusIT
{
	private static EntityManagerFactory emf;
	private static EntityManager em;
	private static JeeslSecurityFacade<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityMenu,SecurityTestUser> fSecurity;
	
	private static SecurityTestUser user;
	private static SecurityContext ctx;
	private static SecurityRole r3;
	
	@BeforeAll public static void init()
	{
		emf = Persistence.createEntityManagerFactory("jeesl-security-test");
		em = emf.createEntityManager();
		
		@SuppressWarnings({"rawtypes","unchecked"})
		SecurityFactoryBuilder fb = new SecurityFactoryBuilder(IoLang.class,IoDescription.class,
				SecurityCategory.class,SecurityRole.class,SecurityView.class,SecurityUsecase.class,SecurityAction.class,
				SecurityTemplate.class,SecurityContext.class,SecurityMenu.class,
				null,null,null,null,SecurityTestUser.class);
		fSecurity = new JeeslSecurityFacadeBean(em,fb);
		
		em.getTransaction().begin();
		
		SecurityCategory category = new SecurityCategory();
		category.setCode("it"); category.setType("test"); category.setVisible(true);
		em.persist(category);
		
		ctx = context(em,"it");
		SecurityContext ctxOther = context(em,"other");
		
		SecurityView vDirect = view(em,category,"vDirect",false,true);
		SecurityView vUsecase = view(em,category,"vUsecase",false,true);
		SecurityView vForeign = view(em,category,"vForeign",false,true);
		SecurityView vPublic = view(em,category,"vPublic",true,true);
		SecurityView vHidden = view(em,category,"vHidden",false,false);
		SecurityView vDup = view(em,category,"vDup",false,true);
		SecurityView vCtx2 = view(em,category,"vCtx2",false,true);
		
		SecurityUsecase u1 = usecase(em,category,"u1");
		u1.getViews().add(vUsecase);
		u1.getViews().add(vDup);
		
		SecurityRole r1 = role(em,category,"r1");
		r1.getViews().add(vDirect);
		r1.getViews().add(vHidden);
		r1.getViews().add(vDup);
		r1.getViews().add(vCtx2);
		r1.getUsecases().add(u1);
		
		r3 = role(em,category,"r3");
		r3.getViews().add(vForeign);
		
		menu(em,ctx,vDirect);
		menu(em,ctx,vUsecase);
		menu(em,ctx,vForeign);
		menu(em,ctx,vPublic);
		menu(em,ctx,vHidden);
		menu(em,ctx,vDup);
		menu(em,ctxOther,vCtx2);
		
		user = new SecurityTestUser();
		user.setEmail("it@example.org");
		user.setFirstName("Integration");
		user.setLastName("Test");
		user.getRoles().add(r1);
		em.persist(user);
		
		em.getTransaction().commit();
	}
	
	@BeforeEach public void clear() {em.clear();}
	
	@AfterAll public static void close()
	{
		if(em!=null) {em.close();}
		if(emf!=null) {emf.close();}
	}
	
	@Test public void menuOfUserRole()
	{
		List<String> codes = codes(menus(queryWithUser()));
		
		Assertions.assertTrue(codes.contains("vDirect"));
		Assertions.assertFalse(codes.contains("vForeign"));
	}
	
	@Test public void menuOfUsecaseOfUserRole()
	{
		List<String> codes = codes(menus(queryWithUser()));
		
		Assertions.assertTrue(codes.contains("vUsecase"));
		Assertions.assertFalse(codes.contains("vForeign"));
	}
	
	@Test public void menuWithoutSupportedPath()
	{
		List<String> codes = codes(menus(queryWithUser()));
		
		Assertions.assertFalse(codes.contains("vForeign"));
		Assertions.assertFalse(codes.isEmpty());
	}
	
	@Test public void flagsOfTheViewDoNotRestrict()
	{
		List<String> codes = codes(menus(queryWithUser()));
		
		Assertions.assertFalse(codes.contains("vPublic"));
		Assertions.assertTrue(codes.contains("vHidden"));
	}
	
	@Test public void severalPathsGrantMenuOnce()
	{
		List<SecurityMenu> result = menus(queryWithUser());
		
		Assertions.assertEquals(1,count(result,"vDup"));
	}
	
	@Test public void rolesOfTheQuery()
	{
		EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query = query();
		query.add(r3);
		List<String> codes = codes(menus(query));
		
		Assertions.assertTrue(codes.contains("vForeign"));
		Assertions.assertFalse(codes.contains("vDirect"));
		Assertions.assertFalse(codes.contains("vPublic"));
	}
	
	@Test public void absentRoleListAddsNoPath()
	{
		List<String> codes = codes(menus(queryWithUser()));
		
		Assertions.assertTrue(codes.contains("vDirect"));
		Assertions.assertFalse(codes.contains("vForeign"));
	}
	
	@Test public void queryWithoutUserAndRoleAppliesFiltersOnly()
	{
		List<String> codes = codes(menus(query()));
		
		Assertions.assertTrue(codes.contains("vForeign"));
		Assertions.assertTrue(codes.contains("vPublic"));
		Assertions.assertTrue(codes.contains("vHidden"));
		Assertions.assertTrue(codes.contains("vCtx2"));
	}
	
	@Test public void contextFilterRemainsEffective()
	{
		Assertions.assertTrue(codes(menus(queryWithUser())).contains("vCtx2"));
		
		EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query = queryWithUser();
		query.add(ctx);
		List<String> codes = codes(menus(query));
		
		Assertions.assertTrue(codes.contains("vDirect"));
		Assertions.assertFalse(codes.contains("vCtx2"));
	}
	
	@Test public void maxResultsRemainsEffective()
	{
		EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query = queryWithUser();
		query.maxResults(2);
		List<SecurityMenu> result = menus(query);
		
		Assertions.assertEquals(2,result.size());
	}
	
	private EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query()
	{
		return new EjbSecurityQuery<>();
	}
	
	private EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> queryWithUser()
	{
		EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query = query();
		query.add(user);
		return query;
	}
	
	private List<SecurityMenu> menus(EjbSecurityQuery<SecurityCategory,SecurityRole,SecurityView,SecurityUsecase,SecurityAction,SecurityContext,SecurityTestUser> query)
	{
		return fSecurity.fSecurityMenus(query);
	}
	
	private List<String> codes(List<SecurityMenu> list)
	{
		List<String> codes = new ArrayList<String>();
		for(SecurityMenu menu : list) {codes.add(menu.getView().getCode());}
		return codes;
	}
	
	private int count(List<SecurityMenu> list, String code)
	{
		int count = 0;
		for(SecurityMenu menu : list) {if(menu.getView().getCode().equals(code)) {count++;}}
		return count;
	}
	
	private static SecurityContext context(EntityManager em, String code)
	{
		SecurityContext context = new SecurityContext();
		context.setCode(code);
		em.persist(context);
		return context;
	}
	
	private static SecurityView view(EntityManager em, SecurityCategory category, String code, boolean accessPublic, boolean visible)
	{
		SecurityView view = new SecurityView();
		view.setCategory(category); view.setCode(code); view.setVisible(visible); view.setAccessPublic(accessPublic);
		em.persist(view);
		return view;
	}
	
	private static SecurityMenu menu(EntityManager em, SecurityContext context, SecurityView view)
	{
		SecurityMenu menu = new SecurityMenu();
		menu.setContext(context); menu.setView(view); menu.setVisible(true);
		em.persist(menu);
		return menu;
	}
	
	private static SecurityUsecase usecase(EntityManager em, SecurityCategory category, String code)
	{
		SecurityUsecase usecase = new SecurityUsecase();
		usecase.setCategory(category); usecase.setCode(code); usecase.setVisible(true);
		em.persist(usecase);
		return usecase;
	}
	
	private static SecurityRole role(EntityManager em, SecurityCategory category, String code)
	{
		SecurityRole role = new SecurityRole();
		role.setCategory(category); role.setCode(code); role.setVisible(true);
		em.persist(role);
		return role;
	}
}




