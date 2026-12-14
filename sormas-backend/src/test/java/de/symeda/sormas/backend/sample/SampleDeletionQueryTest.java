package de.symeda.sormas.backend.sample;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Expression;
import javax.persistence.criteria.Path;
import javax.persistence.criteria.Predicate;
import javax.persistence.criteria.Root;

import org.junit.jupiter.api.Test;

import de.symeda.sormas.backend.common.AbstractDomainObject;
import de.symeda.sormas.backend.common.CoreAdo;

public class SampleDeletionQueryTest {

    @SuppressWarnings("unchecked")
    @Test
    public void isDeletedQueriesTheSampleUuid() throws ReflectiveOperationException {
        EntityManager em = mock(EntityManager.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class);
        CriteriaQuery<Long> criteria = mock(CriteriaQuery.class);
        Root<Sample> sample = mock(Root.class);
        Path<Boolean> deleted = mock(Path.class);
        Path<String> uuid = mock(Path.class);
        Predicate deletedPredicate = mock(Predicate.class);
        Predicate uuidPredicate = mock(Predicate.class);
        Predicate bothPredicates = mock(Predicate.class);
        Expression<Long> countExpression = mock(Expression.class);
        TypedQuery<Long> result = mock(TypedQuery.class);

        when(em.getCriteriaBuilder()).thenReturn(cb);
        when(cb.createQuery(Long.class)).thenReturn(criteria);
        when(criteria.from(Sample.class)).thenReturn(sample);
        when(sample.<Boolean>get(CoreAdo.DELETED)).thenReturn(deleted);
        when(sample.<String>get(AbstractDomainObject.UUID)).thenReturn(uuid);
        when(cb.isTrue(deleted)).thenReturn(deletedPredicate);
        when(cb.equal(uuid, "sample-uuid")).thenReturn(uuidPredicate);
        when(cb.and(deletedPredicate, uuidPredicate)).thenReturn(bothPredicates);
        when(criteria.where(bothPredicates)).thenReturn(criteria);
        when(cb.count(sample)).thenReturn(countExpression);
        when(criteria.select(countExpression)).thenReturn(criteria);
        when(em.createQuery(criteria)).thenReturn(result);

        SampleFacadeEjb facade = new SampleFacadeEjb();
        Field entityManager = SampleFacadeEjb.class.getDeclaredField("em");
        entityManager.setAccessible(true);
        entityManager.set(facade, em);

        when(result.getSingleResult()).thenReturn(1L, 0L);
        assertTrue(facade.isDeleted("sample-uuid"));
        assertFalse(facade.isDeleted("sample-uuid"));
        verify(criteria, org.mockito.Mockito.times(2)).from(Sample.class);
        verify(sample, org.mockito.Mockito.times(2)).get(CoreAdo.DELETED);
        verify(sample, org.mockito.Mockito.times(2)).get(AbstractDomainObject.UUID);
    }
}
