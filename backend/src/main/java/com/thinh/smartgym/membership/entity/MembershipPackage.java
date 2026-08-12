package com.thinh.smartgym.membership.entity;

import com.thinh.smartgym.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "membership_packages", uniqueConstraints = {
    @UniqueConstraint(name = "uk_membership_packages_normalized_name", columnNames = "normalized_name")
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MembershipPackage extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "normalized_name", nullable = false, unique = true, length = 100)
    private String normalizedName;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "duration_days", nullable = false)
    private Short durationDays;

    @Column(name = "duration_months", nullable = false)
    private Byte durationMonths;

    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public MembershipPackage(
            String name,
            String normalizedName,
            String description,
            byte durationMonths,
            BigDecimal price
    ) {
        update(name, normalizedName, description, durationMonths, price);
    }

    public MembershipPackage(
            String name,
            String normalizedName,
            String description,
            short legacyDurationDays,
            BigDecimal price
    ) {
        this(name, normalizedName, description, toMonths(legacyDurationDays), price);
    }

    public void update(
            String name,
            String normalizedName,
            String description,
            byte durationMonths,
            BigDecimal price
    ) {
        this.name = Objects.requireNonNull(name);
        this.normalizedName = Objects.requireNonNull(normalizedName);
        this.description = description;
        this.durationMonths = durationMonths;
        this.durationDays = (short) (durationMonths * 30);
        this.price = Objects.requireNonNull(price);
    }

    public void update(
            String name,
            String normalizedName,
            String description,
            short legacyDurationDays,
            BigDecimal price
    ) {
        update(name, normalizedName, description, toMonths(legacyDurationDays), price);
    }

    private static byte toMonths(short durationDays) {
        return (byte) Math.max(1, Math.min(36, Math.round(durationDays / 30.4375f)));
    }

    public void deactivate() {
        this.active = false;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        MembershipPackage other = (MembershipPackage) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

    @Override
    public String toString() {
        return "MembershipPackage{id=" + id + ", name='" + name + "', active=" + active + "}";
    }
}
