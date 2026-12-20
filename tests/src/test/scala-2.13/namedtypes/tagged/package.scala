package namedtypes

import cats.{Comonad, Functor}
import monocle.Iso
import pl.iterators.kebs.tagged._

package object tagged {
  implicit def taggedNestedIso[A, B, C]
      : Iso[A @@ (B with C), (A @@ B) @@ C] =
    Iso[A @@ (B with C), (A @@ B) @@ C] { fa =>
      fa.@@[C]
    } { nested =>
      nested.andTaggedWith[B]
    }

  implicit def taggedFunctor[U]: Functor[* @@ U] =
    new Functor[* @@ U] {
      override def map[A, B](fa: A @@ U)(f: A => B): B @@ U =
        f(fa).@@[U]
    }

  implicit def taggedComonad[U]: Comonad[* @@ U] =
    new Comonad[* @@ U] {
      override def extract[A](fa: A @@ U): A = fa

      override def coflatten[A](fa: A @@ U): (A @@ U) @@ U =
        taggedNestedIso.get(s = fa)

      override def map[A, B](fa: A @@ U)(f: A => B): B @@ U =
        taggedFunctor[U].map[A, B](fa)(f)

      override def coflatMap[A, B](fa: A @@ U)(f: A @@ U => B): B @@ U =
        map(coflatten(fa))(f)
    }
}
