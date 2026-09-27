package com.hr_assist.help.feature.interview.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = { "category", "translations"})
public class QuestionEntity {
	  @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @ManyToOne
	    @JoinColumn(name = "category_id")
	    private CategoryEntity category;

	    private Integer difficulty; // 1-5

	    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	    private Set<QuestionTranslationEntity> translations = new HashSet<>();

		@Override
		public boolean equals(Object o) {
			if (this == o) return true;
			if (!(o instanceof QuestionEntity other)) return false;
			return id != null && id.equals(other.id);
		}

		@Override
		public int hashCode() {
			return getClass().hashCode();
		}
}