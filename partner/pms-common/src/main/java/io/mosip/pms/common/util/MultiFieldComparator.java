/*
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at https://mozilla.org/MPL/2.0/.
 */

package io.mosip.pms.common.util;

import java.io.Serializable;
import java.util.Comparator;
import java.util.List;

public class MultiFieldComparator<T> implements Comparator<T>,Serializable {
	/**
	 * 
	 */
	private static final long serialVersionUID = 721977042013245480L;
	private List<FieldComparator<T>> listComparators;

	public MultiFieldComparator(List<FieldComparator<T>> listComparators) {
		this.listComparators = listComparators;
	}

	@Override
	public int compare(T o1, T o2) {
		for (FieldComparator<T> comparator : listComparators) {
			int result = comparator.compare(o1, o2);
			if (result != 0) {
				return result;
			}
		}
		return 0;
	}

}